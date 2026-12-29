package com.isininis.web;

import com.isininis.merkezi.MerkeziAtamaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merkezi-atama")
public class MerkeziAtamaController {
    private final MerkeziAtamaService service;

    public MerkeziAtamaController(MerkeziAtamaService service) {
        this.service = service;
    }

    @GetMapping
    public MerkeziAtamaService.MerkeziResponse current() {
        return service.current();
    }

    @GetMapping("/nitelikler")
    public java.util.List<MerkeziAtamaService.NitelikOption> nitelikler() {
        return service.nitelikler();
    }
}
