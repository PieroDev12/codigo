package com.codigo.cowork.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InfoController {

    @GetMapping("/info")
    public Map<String, String> getInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("appName", "cowork-api");
        info.put("nombre", "cowork-api");
        info.put("version", "1.0.0");
        info.put("autor", "Pedro Lopez");
        return info;
    }
}
