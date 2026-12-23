package com.isininis.source;

import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import com.isininis.text.SafeUrls;

public final class PageClient {
    public static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private final CookieManager cookies = new CookieManager();
    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .cookieHandler(cookies)
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    public String get(String url) throws IOException, InterruptedException {
        return get(url, Map.of());
    }

    public String getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(22))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .header("Accept-Language", "tr-TR,tr;q=0.9,en;q=0.8")
                .GET()
                .build();
        return send(request);
    }

    public String get(String url, Map<String, String> extraHeaders) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(22))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "tr-TR,tr;q=0.9,en;q=0.8");
        for (Map.Entry<String, String> header : extraHeaders.entrySet()) {
            builder.header(header.getKey(), header.getValue());
        }
        return send(builder.GET().build());
    }

    public record Binary(byte[] body, String contentType) {}

    /** Raw download (PDF etc.). Extra headers such as Referer can be supplied. */
    public Binary getBytes(String url, Map<String, String> extraHeaders) throws IOException, InterruptedException {
        return getBytes(url, extraHeaders, true);
    }

    public Binary getBytesNoRedirect(String url, Map<String, String> extraHeaders) throws IOException, InterruptedException {
        return getBytes(url, extraHeaders, false);
    }

    private Binary getBytes(String url, Map<String, String> extraHeaders, boolean followRedirects) throws IOException, InterruptedException {
        HttpClient client = followRedirects ? http : HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(12))
                .build();
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", USER_AGENT)
                .header("Accept-Language", "tr-TR,tr;q=0.9,en;q=0.8");
        for (Map.Entry<String, String> header : extraHeaders.entrySet()) {
            builder.header(header.getKey(), header.getValue());
        }
        HttpRequest current = builder.GET().build();
        HttpResponse<byte[]> response = sendBytes(client, current);
        if (!followRedirects) {
            if (redirect(response.statusCode())) {
                throw new IOException("HTTP " + response.statusCode());
            }
            return new Binary(response.body(), response.headers().firstValue("Content-Type").orElse(""));
        }
        for (int hop = 0; hop < 6 && redirect(response.statusCode()); hop++) {
            current = nextRequest(current, response);
            response = sendBytes(client, current);
        }
        if (redirect(response.statusCode())) {
            throw new IOException("Çok fazla yönlendirme.");
        }
        return new Binary(response.body(), response.headers().firstValue("Content-Type").orElse(""));
    }

    public String postForm(String url, Map<String, String> form) throws IOException, InterruptedException {
        String body = form.entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue() == null ? "" : entry.getValue()))
                .reduce((a, b) -> a + "&" + b)
                .orElse("");
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(35))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Referer", url)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return send(request);
    }

    public String postJson(String url, String json) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request);
    }

    public String postJson(String url, String json, String origin, String referer) throws IOException, InterruptedException {
        return postJson(url, json, origin, referer, "application/json", "application/json, text/plain, */*");
    }

    public String postJson(String url, String json, String origin, String referer, String contentType, String accept)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("User-Agent", USER_AGENT)
                .header("Accept", accept)
                .header("Content-Type", contentType)
                .header("Origin", origin)
                .header("Referer", referer)
                .header("X-Requested-With", "XMLHttpRequest");
        if (origin != null && origin.contains("ilan.gov.tr")) {
            builder.header("x-request-origin", "IGT-UI");
        }
        String xsrf = cookies.getCookieStore().get(URI.create(url)).stream()
                .filter(cookie -> "XSRF-TOKEN".equals(cookie.getName()))
                .map(HttpCookie::getValue)
                .findFirst()
                .orElse("");
        if (!xsrf.isBlank()) {
            builder.header("X-XSRF-TOKEN", xsrf);
        }
        return send(builder.POST(HttpRequest.BodyPublishers.ofString(json)).build());
    }

    private String send(HttpRequest request) throws IOException, InterruptedException {
        IOException last = null;
        HttpRequest current = request;
        for (int hop = 0; hop < 6; hop++) {
            HttpResponse<String> response = null;
            for (int attempt = 0; attempt < 4; attempt++) {
                response = http.send(current, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                int status = response.statusCode();
                if (status < 400) {
                    break;
                }
                last = new IOException("HTTP " + status);
                if (!retryable(status) || attempt == 3) {
                    throw last;
                }
                Thread.sleep(retryWaitMs(response, attempt));
            }
            if (response == null) {
                throw last == null ? new IOException("Kaynak okunamadı.") : last;
            }
            if (!redirect(response.statusCode())) {
                return response.body();
            }
            current = nextRequest(current, response);
        }
        throw new IOException("Çok fazla yönlendirme.");
    }

    private HttpResponse<byte[]> sendBytes(HttpRequest request) throws IOException, InterruptedException {
        return sendBytes(http, request);
    }

    private HttpResponse<byte[]> sendBytes(HttpClient client, HttpRequest request) throws IOException, InterruptedException {
        IOException last = null;
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            int status = response.statusCode();
            if (status < 400) {
                return response;
            }
            last = new IOException("HTTP " + status);
            if (!retryable(status) || attempt == 3) {
                throw last;
            }
            Thread.sleep(retryWaitMs(response, attempt));
        }
        throw last;
    }

    private static boolean retryable(int status) {
        return status == 429 || status == 502 || status == 503 || status == 504;
    }

    private static boolean redirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }

    private static HttpRequest nextRequest(HttpRequest current, HttpResponse<?> response) throws IOException {
        String location = response.headers().firstValue("Location").orElse("");
        if (location.isBlank()) {
            throw new IOException("Yönlendirme adresi yok.");
        }
        URI next = current.uri().resolve(location);
        if (!SafeUrls.sameHttpsSite(current.uri(), next)) {
            throw new IOException("Yönlendirme bu kaynak için kapalı.");
        }
        return HttpRequest.newBuilder(current, (name, value) -> true)
                .uri(next)
                .GET()
                .build();
    }

    private static long retryWaitMs(HttpResponse<?> response, int attempt) {
        String retryAfter = response.headers().firstValue("Retry-After").orElse("");
        if (retryAfter.matches("\\d+")) {
            long seconds = Long.parseLong(retryAfter);
            return Math.min(8_000L, Math.max(1_000L, seconds * 1000L));
        }
        return Math.min(8_000L, 1500L * (attempt + 1L) * (attempt + 1L));
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
