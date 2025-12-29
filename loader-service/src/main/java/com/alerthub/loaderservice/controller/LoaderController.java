package com.alerthub.loaderservice.controller;

import com.alerthub.loaderservice.service.LoaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loader")
@RequiredArgsConstructor
public class LoaderController {

    private final LoaderService loaderService;

    @PostMapping("/scan")
    public String scan() {
        loaderService.loadAllPlatforms();
        return "Scan started";
    }
}
