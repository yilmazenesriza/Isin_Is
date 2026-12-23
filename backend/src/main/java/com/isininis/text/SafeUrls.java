package com.isininis.text;

import java.net.URI;
import java.util.Locale;

public final class SafeUrls {
    private SafeUrls() {
    }

    public static String httpsOnly(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        try {
            URI uri = URI.create(url.trim());
            if (!allowedHttps(uri)) {
                return "";
            }
            return uri.toString();
        } catch (IllegalArgumentException ex) {
            return "";
        }
    }

    public static boolean httpsHost(String url, String... hosts) {
        String safe = httpsOnly(url);
        if (safe.isBlank() || hosts == null) {
            return false;
        }
        String host = URI.create(safe).getHost();
        for (String allowed : hosts) {
            if (allowed != null && host.equalsIgnoreCase(allowed)) {
                return true;
            }
        }
        return false;
    }

    public static boolean sameHttpsSite(URI from, URI to) {
        return allowedHttps(from) && allowedHttps(to) && hostKey(from.getHost()).equals(hostKey(to.getHost()));
    }

    private static boolean allowedHttps(URI uri) {
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getHost().isBlank()) {
            return false;
        }
        if (uri.getUserInfo() != null) {
            return false;
        }
        int port = uri.getPort();
        return port == -1 || port == 443;
    }

    private static String hostKey(String host) {
        String value = host.toLowerCase(Locale.ROOT);
        return value.startsWith("www.") ? value.substring(4) : value;
    }
}
