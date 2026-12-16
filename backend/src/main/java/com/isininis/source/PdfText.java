package com.isininis.source;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

final class PdfText {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    private PdfText() {}

    static String read(String url, int maxPages) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(22))
                    .header("User-Agent", PageClient.USER_AGENT)
                    .GET()
                    .build();
            HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                return "";
            }
            try (InputStream in = response.body()) {
                return fromBytes(in.readAllBytes(), maxPages);
            }
        } catch (Exception ex) {
            return "";
        }
    }

    /** Extracts text from the first pages of an already downloaded PDF; empty when unreadable or image-only. */
    static String fromBytes(byte[] data, int maxPages) {
        try (PDDocument doc = Loader.loadPDF(data)) {
            if (doc.getNumberOfPages() == 0) {
                return "";
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(Math.min(maxPages, doc.getNumberOfPages()));
            return stripper.getText(doc).replaceAll("\\s+", " ").trim();
        } catch (Exception ex) {
            return "";
        }
    }
}
