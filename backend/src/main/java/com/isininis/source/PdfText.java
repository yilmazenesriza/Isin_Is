package com.isininis.source;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

final class PdfText {
    private PdfText() {}

    static String read(String url, int maxPages) {
        try {
            PageClient.Binary document = new PageClient().getBytes(url, java.util.Map.of());
            return fromBytes(document.body(), maxPages);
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
