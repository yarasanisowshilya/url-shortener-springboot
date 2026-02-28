package com.example.urlshortener.controller;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.service.UrlService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
public class UrlController {

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public Map<String, String> shorten(@RequestBody Map<String, Object> request) {
        String longUrl = request.get("longUrl").toString();
        Integer expiryDays = request.get("expiryDays") != null 
                ? Integer.parseInt(request.get("expiryDays").toString()) : null;

        UrlMapping url = service.shortenUrl(longUrl, expiryDays);

        return Map.of("shortUrl", "http://localhost:8080/" + url.getShortCode());
    }

    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode, HttpServletResponse response) throws IOException {
        UrlMapping url = service.getOriginalUrl(shortCode);
        response.sendRedirect(url.getLongUrl());
    }
}
