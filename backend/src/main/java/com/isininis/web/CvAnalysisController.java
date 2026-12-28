package com.isininis.web;

import com.isininis.auth.CurrentUser;
import com.isininis.auth.RequestLimiter;
import com.isininis.cv.CvAnalysisService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/cv-analysis")
public class CvAnalysisController {
    private final CvAnalysisService analysis;
    private final CurrentUser currentUser;
    private final RequestLimiter limiter;

    public CvAnalysisController(CvAnalysisService analysis, CurrentUser currentUser, RequestLimiter limiter) {
        this.analysis = analysis;
        this.currentUser = currentUser;
        this.limiter = limiter;
    }

    @GetMapping
    public Map<String, Boolean> status() {
        return Map.of("ready", analysis.ready());
    }

    @PostMapping
    public CvAnalysisService.CvAnalysisResult analyze(@RequestParam(value = "text", required = false) String text,
                                                      @RequestParam(value = "file", required = false) MultipartFile file,
                                                      @RequestParam(value = "targetJob", required = false) String targetJob,
                                                      HttpServletRequest request) {
        limiter.check("cv-analysis", request, currentUser.require().getEmail(), 8, Duration.ofDays(1));
        return analysis.analyze(text, file, targetJob);
    }
}
