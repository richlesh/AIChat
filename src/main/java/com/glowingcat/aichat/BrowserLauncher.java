/*
 * (c) 2026 Glowing Cat Software
 */

/**
 * BrowserLauncher.java
 *
 * Opens a URL in the system browser without blocking or deadlocking the UI.
 */
package com.glowingcat.aichat;

import java.awt.Desktop;
import java.net.URI;

/**
 * Opens URLs in the system browser on a background thread.
 *
 * <p>On Linux, {@link Desktop#browse(URI)} goes through AWT's GTK integration.
 * Calling it from the JavaFX application thread (for example from a WebView
 * click handler) deadlocks against JavaFX's own GTK main loop and freezes the
 * application. On Linux this class therefore runs {@code xdg-open} directly,
 * and on every platform the launch happens off the UI threads.
 */
public final class BrowserLauncher {

    private BrowserLauncher() {}

    /**
     * Opens {@code url} in the default browser. Returns immediately; failures
     * are ignored.
     *
     * @param url an absolute URL such as {@code https://example.com/}
     */
    public static void open(String url) {
        if (url == null || url.isBlank()) return;
        final URI uri;
        try {
            uri = new URI(url.trim());
        } catch (Exception ex) {
            return;
        }
        Thread t = new Thread(() -> launch(uri), "BrowserLauncher");
        t.setDaemon(true);
        t.start();
    }

    private static void launch(URI uri) {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("linux") || os.contains("bsd")) {
            try {
                new ProcessBuilder("xdg-open", uri.toString())
                        .redirectErrorStream(true)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .start();
                return;
            } catch (Exception ex) {
                // xdg-open missing; fall back to AWT below
            }
        }
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);
            }
        } catch (Exception ex) {
            // Silently fail
        }
    }
}
