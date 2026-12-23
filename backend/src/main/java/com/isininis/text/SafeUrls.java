package com.isininis.text;

import java.net.URI;

public final class SafeUrls {
    private SafeUrls() {
    }

    public static String httpsOnly(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        try {
            URI uri = URI.create(url.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getHost().isBlank()) {
                return "";
            }
            if (uri.getUserInfo() != null) {
                return "";
            }
            return uri.toString();
        } catch (IllegalArgumentException ex) {
            return "";
        }
    }
}
