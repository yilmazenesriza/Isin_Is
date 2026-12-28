package com.isininis.cv;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.isininis.auth.CurrentUser;
import com.isininis.text.TurkishDates;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CvAnalysisService {
    private static final int MAX_CHARS = 16000;
    private static final int MAX_PDF_PAGES = 8;
    private static final long MAX_PDF_BYTES = 2_000_000;

    private final CurrentUser currentUser;
    private final GeminiClient gemini;
    private final ObjectMapper mapper;

    public CvAnalysisService(CurrentUser currentUser, GeminiClient gemini, ObjectMapper mapper) {
        this.currentUser = currentUser;
        this.gemini = gemini;
        this.mapper = mapper;
    }

    public boolean ready() {
        currentUser.require();
        return gemini.configured();
    }

    public CvAnalysisResult analyze(String text, MultipartFile file, String targetJob) {
        currentUser.require();
        if (!gemini.configured()) {
            throw new IllegalArgumentException("CV analizi şu an kullanılamıyor.");
        }
        String cv = cvText(text, file);
        String job = targetJob == null ? "" : targetJob.trim();
        if (job.length() > 4000) {
            job = job.substring(0, 4000);
        }
        String raw = gemini.complete(prompt(cv, job));
        return parse(raw);
    }

    private String cvText(String text, MultipartFile file) {
        String pasted = text == null ? "" : text.trim();
        if (file != null && !file.isEmpty()) {
            if (file.getSize() > MAX_PDF_BYTES) {
                throw new IllegalArgumentException("PDF en fazla 2 MB olabilir.");
            }
            String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
            String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
            if (!name.endsWith(".pdf") && !type.contains("pdf")) {
                throw new IllegalArgumentException("Yalnızca PDF dosyası yüklenebilir.");
            }
            try {
                pasted = pdfText(file.getBytes());
            } catch (IllegalArgumentException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new IllegalArgumentException("PDF okunamadı. Metin içeren bir PDF yükle veya metni yapıştır.");
            }
        }
        pasted = pasted.replace('\u0000', ' ').trim();
        if (pasted.length() < 80) {
            throw new IllegalArgumentException("CV metni çok kısa. PDF yükle veya CV metnini yapıştır.");
        }
        if (pasted.length() > MAX_CHARS) {
            pasted = pasted.substring(0, MAX_CHARS);
        }
        return pasted;
    }

    private String pdfText(byte[] data) throws Exception {
        try (PDDocument doc = Loader.loadPDF(data)) {
            if (doc.getNumberOfPages() == 0) {
                throw new IllegalArgumentException("PDF boş.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(Math.min(MAX_PDF_PAGES, doc.getNumberOfPages()));
            String text = stripper.getText(doc).replaceAll("\\s+", " ").trim();
            if (text.length() < 80) {
                throw new IllegalArgumentException("PDF’den metin okunamadı. Taranmış görüntü yerine metin içeren PDF yükle veya metni yapıştır.");
            }
            return text;
        }
    }

    private String prompt(String cv, String job) {
        String today = LocalDate.now(TurkishDates.ISTANBUL)
                .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR")));
        return """
                Sen İşin İş sitesinde çalışan bir CV inceleme yardımcısısın. Türkçe yanıt ver.
                Bugünün tarihi %s. Bu tarihi yalnızca geçmiş ile geleceği ayırmak için kullan; yanıtta bugünün tarihini yazma.
                Kendi eğitim kesitindeki yılı bugün sanma.
                Bugünden önceki veya bugüne denk gelen bir tarih gelecek değildir. Bunu yazım hatası veya gelecek deneyim diye yazma.
                Ay ve yıl yazılmışsa, o ay bugünden önce bitmişse tarih geçmiştedir.
                Bir tarihi yalnızca bugünden sonraysa gelecek tarih veya olası yazım hatası olarak belirt.
                Geçmiş bir başlangıç tarihinin bugüne yakın olmasını, deneyimin yeni veya kısa olmasını eksik ya da sorun olarak yazma.
                Tarihleri İngilizce ay adıyla tekrar etme. CV'deki tarihleri olduğu gibi bırak.
                Yalnızca verilen CV metnine dayan. CV'de olmayan deneyim, diploma, puan veya beceri uydurma.
                Sonuç bir işe alım kararı değildir. İşverene gönderilmez.
                Yanıtı yalnızca şu JSON şemasıyla ver:
                {
                  "summary": "2-4 cümlelik özet",
                  "strengths": ["güçlü yan"],
                  "gaps": ["eksik veya net olmayan nokta"],
                  "readability": "okunabilirlik ve ATS açısından kısa değerlendirme",
                  "suggestions": ["somut düzeltme önerisi"],
                  "extracted": {
                    "occupation": "CV'den okunan meslek veya boş",
                    "department": "bölüm veya boş",
                    "city": "şehir veya boş",
                    "skills": ["yetenek"]
                  }
                }
                strengths, gaps, suggestions ve skills en fazla 6 madde olsun.
                Hedef ilan metni boş değilse önerileri o ilana göre yaz. Boşsa genel iş başvurusu için yaz.

                HEDEF İLAN:
                %s

                CV METNİ:
                %s
                """.formatted(today, job.isBlank() ? "(yok)" : job, cv);
    }

    private CvAnalysisResult parse(String raw) {
        try {
            String json = raw.trim();
            if (json.startsWith("```")) {
                json = json.replaceFirst("^```(?:json)?", "").replaceFirst("```$", "").trim();
            }
            JsonNode node = mapper.readTree(json);
            return new CvAnalysisResult(
                    text(node, "summary"),
                    list(node.path("strengths")),
                    list(node.path("gaps")),
                    text(node, "readability"),
                    list(node.path("suggestions")),
                    text(node.path("extracted"), "occupation"),
                    text(node.path("extracted"), "department"),
                    text(node.path("extracted"), "city"),
                    list(node.path("extracted").path("skills"))
            );
        } catch (Exception ex) {
            throw new IllegalArgumentException("CV analizi okunamadı. Biraz sonra yeniden dene.");
        }
    }

    private static String text(JsonNode node, String field) {
        return node.path(field).asText("").trim();
    }

    private static List<String> list(JsonNode node) {
        List<String> values = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                String value = item.asText("").trim();
                if (!value.isBlank()) {
                    values.add(value);
                }
                if (values.size() == 6) {
                    break;
                }
            }
        }
        return values;
    }

    public record CvAnalysisResult(
            String summary,
            List<String> strengths,
            List<String> gaps,
            String readability,
            List<String> suggestions,
            String occupation,
            String department,
            String city,
            List<String> skills
    ) {
    }
}
