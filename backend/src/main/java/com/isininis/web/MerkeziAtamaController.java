package com.isininis.web;

import com.isininis.merkezi.MerkeziAtamaService;
import com.isininis.merkezi.MerkeziPreferenceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/merkezi-atama")
public class MerkeziAtamaController {
    private final MerkeziAtamaService service;
    private final MerkeziPreferenceService preferences;

    public MerkeziAtamaController(MerkeziAtamaService service, MerkeziPreferenceService preferences) {
        this.service = service;
        this.preferences = preferences;
    }

    @GetMapping
    public MerkeziAtamaService.MerkeziResponse current() {
        return service.current();
    }

    @GetMapping("/nitelikler")
    public java.util.List<MerkeziAtamaService.NitelikOption> nitelikler() {
        return service.nitelikler();
    }

    @GetMapping("/tercihler")
    public MerkeziPreferenceService.PreferenceView preferences() {
        return preferences.current();
    }

    @PutMapping("/tercihler")
    public ResponseEntity<MerkeziPreferenceService.PreferenceView> savePreferences(@RequestBody PreferenceRequest request) {
        MerkeziPreferenceService.PreferenceView view =
                preferences.save(request.account(), request.codes(), request.revision());
        return ResponseEntity.status(view.conflict() ? HttpStatus.CONFLICT : HttpStatus.OK).body(view);
    }

    @PostMapping("/tercihler/aktar")
    public MerkeziPreferenceService.PreferenceView mergePreferences(@RequestBody PreferenceRequest request) {
        return preferences.merge(request.account(), request.codes());
    }

    public record PreferenceRequest(String account, List<String> codes, Long revision) {}
}
