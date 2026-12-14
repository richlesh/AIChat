/*
 * (c) 2026 Glowing Cat Software
 */
package com.glowingcat.aichat;

import java.awt.Component;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Saves the image shown in the lightbox (lightbox.js) to a file the user picks. The WebView
 * cannot download files itself, so the lightbox's Download button calls a JavaScript bridge
 * method that ends up here.
 * <p>
 * Images can be {@code file:} URLs (local images), {@code data:} URLs (embedded images) or
 * {@code http(s):} URLs, which are downloaded. Mermaid diagrams arrive as SVG markup.
 */
public final class LightboxSaver {

    /** The lightbox sends {@code "url"} for an image and {@code "svg"} for a diagram's markup. */
    public static final String KIND_URL = "url";
    public static final String KIND_SVG = "svg";

    private static final long MAX_DOWNLOAD_BYTES = 200L * 1024 * 1024;

    private LightboxSaver() {}

    /**
     * Asks where to save and writes the file. Safe to call from any thread; the dialog is shown
     * on the Swing event thread and the writing (and any download) happens in the background.
     *
     * @param parent        component used to place the dialog (may be null)
     * @param kind          {@link #KIND_URL} or {@link #KIND_SVG}
     * @param data          the image URL, or the SVG markup
     * @param suggestedName file name proposed in the dialog (may be null)
     */
    public static void save(Component parent, String kind, String data, String suggestedName) {
        if (data == null || data.isEmpty()) return;
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> save(parent, kind, data, suggestedName));
            return;
        }
        String name = KIND_SVG.equals(kind)
                ? withExtension(sanitize(suggestedName, "diagram"), "svg")
                : fileNameFor(data, suggestedName);

        FileDialog dialog = new FileDialog(frameOf(parent), AIChatMessages.get("lightbox.saveTitle"), FileDialog.SAVE);
        File downloads = new File(System.getProperty("user.home"), "Downloads");
        if (downloads.isDirectory()) dialog.setDirectory(downloads.getAbsolutePath());
        dialog.setFile(name);
        dialog.setVisible(true);
        if (dialog.getFile() == null) return;
        Path target = new File(dialog.getDirectory(), dialog.getFile()).toPath();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                write(kind, data, target);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(parent,
                            AIChatMessages.get("lightbox.saveFailed", String.valueOf(cause.getMessage())),
                            AIChatMessages.get("lightbox.saveTitle"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /** Writes the image or SVG markup to {@code target}. */
    public static void write(String kind, String data, Path target) throws IOException, InterruptedException {
        if (KIND_SVG.equals(kind)) {
            String svg = data.startsWith("<?xml") ? data : "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + data;
            Files.writeString(target, svg, StandardCharsets.UTF_8);
            return;
        }
        String lower = data.toLowerCase(Locale.ROOT);
        if (lower.startsWith("data:")) {
            Files.write(target, decodeDataUrl(data));
        } else if (lower.startsWith("file:")) {
            Path source = Path.of(URI.create(stripQuery(data)));
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        } else if (lower.startsWith("http://") || lower.startsWith("https://")) {
            download(data, target);
        } else {
            throw new IOException("Unsupported image address: " + data);
        }
    }

    private static void download(String url, Path target) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("User-Agent", "Mozilla/5.0 (PurplePlatypus)")
                .GET().build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream in = response.body()) {
            if (response.statusCode() / 100 != 2) {
                throw new IOException("HTTP " + response.statusCode());
            }
            Path tmp = Files.createTempFile(target.getParent(), ".download-", ".tmp");
            try {
                long total = 0;
                try (var out = Files.newOutputStream(tmp)) {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > MAX_DOWNLOAD_BYTES) throw new IOException("The image is too large.");
                        out.write(buf, 0, n);
                    }
                }
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
        }
    }

    /** Bytes of a {@code data:} URL, base64 or percent-encoded. */
    public static byte[] decodeDataUrl(String url) throws IOException {
        int comma = url.indexOf(',');
        if (comma < 0) throw new IOException("Malformed data URL");
        String meta = url.substring(5, comma).toLowerCase(Locale.ROOT);
        String payload = url.substring(comma + 1);
        if (meta.endsWith(";base64")) {
            return Base64.getMimeDecoder().decode(payload);
        }
        return URLDecoder.decode(payload.replace("+", "%2B"), StandardCharsets.UTF_8).getBytes(StandardCharsets.UTF_8);
    }

    /** A file name for an image URL: its last path segment, or the suggestion, with a fitting extension. */
    public static String fileNameFor(String url, String suggested) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.startsWith("data:")) {
            int end = lower.indexOf(';');
            int comma = lower.indexOf(',');
            String mime = lower.substring(5, end > 0 && end < comma ? end : Math.max(5, comma));
            return withExtension(sanitize(suggested, "image"), extensionFor(mime));
        }
        String path = stripQuery(url);
        int slash = path.lastIndexOf('/');
        String last = slash >= 0 ? path.substring(slash + 1) : path;
        last = URLDecoder.decode(last.replace("+", "%2B"), StandardCharsets.UTF_8);
        String name = sanitize(last, null);
        if (name == null || !name.contains(".")) {
            return withExtension(sanitize(suggested, name != null ? name : "image"), "png");
        }
        return name;
    }

    private static String extensionFor(String mime) {
        return switch (mime) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/svg+xml" -> "svg";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            case "image/bmp" -> "bmp";
            default -> "png";
        };
    }

    /** A safe file name from {@code name}, or {@code fallback} when nothing usable is left. */
    public static String sanitize(String name, String fallback) {
        if (name == null) return fallback;
        String s = name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        s = s.replaceAll("^\\.+", "");
        if (s.length() > 120) s = s.substring(0, 120);
        return s.isEmpty() ? fallback : s;
    }

    public static String withExtension(String name, String ext) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith("." + ext) || (ext.equals("jpg") && lower.endsWith(".jpeg"))) return name;
        // Replace an image extension of the wrong type; anything else after a dot is part of the name.
        String base = name.replaceFirst("(?i)\\.(png|jpe?g|gif|svg|webp|bmp)$", "");
        return base + "." + ext;
    }

    private static String stripQuery(String url) {
        int q = url.indexOf('?');
        int h = url.indexOf('#');
        int end = url.length();
        if (q >= 0) end = Math.min(end, q);
        if (h >= 0) end = Math.min(end, h);
        return url.substring(0, end);
    }

    private static Frame frameOf(Component c) {
        Window w = c == null ? null : (c instanceof Window win ? win : SwingUtilities.getWindowAncestor(c));
        while (w != null && !(w instanceof Frame)) w = w.getOwner();
        return (Frame) w;
    }
}
