/*
 * (c) 2026 Glowing Cat Software
 */
package com.glowingcat.aichat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Reads small text resources (CSS and similar) from the class path. */
final class ResourceText {

    private ResourceText() {}

    /**
     * Returns the UTF-8 text of a class path resource such as {@code /emoji.css}, or an empty
     * string (after a message on stderr) if it can't be read.
     */
    static String load(String path) {
        try (InputStream in = ResourceText.class.getResourceAsStream(path)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            System.err.println("Missing resource: " + path);
        } catch (Exception e) {
            System.err.println("Failed to load resource: " + path + " - " + e.getMessage());
        }
        return "";
    }
}
