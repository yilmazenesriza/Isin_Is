package com.isininis.web;

import com.isininis.source.PageClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Locale;
import java.util.Map;

/**
 * kamuilan.sbb.gov.tr answers announcement links with a 404 page unless the request carries a Referer from the
 * site itself. A browser clicking through from this app cannot send that header, so the document is fetched
 * server-side and streamed back. Only that one host and path are allowed.
 */
@RestController
@RequestMapping("/api/open")
public class SourceDocumentController {
    private static final String HOST = "kamuilan.sbb.gov.tr";
    private static final String PATH = "/ilanDetay.aspx";

    @GetMapping
    public ResponseEntity<byte[]> open(@RequestParam String url) throws Exception {
        URI uri = URI.create(url);
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || !HOST.equalsIgnoreCase(uri.getHost())
                || uri.getPort() != -1
                || !PATH.equalsIgnoreCase(uri.getPath())) {
            throw new IllegalArgumentException("Bu adres bu uç nokta üzerinden açılamaz.");
        }
        PageClient.Binary document = new PageClient().getBytesNoRedirect(url, Map.of("Referer", "https://" + HOST + "/"));
        if (!document.contentType().toLowerCase(Locale.ROOT).startsWith("application/pdf")) {
            throw new IllegalArgumentException("Kaynak ilan belgesi açılamadı. İlanı kaynağın kendi sayfasından aramayı dene.");
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"ilan.pdf\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(document.body());
    }
}
