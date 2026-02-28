package com.example.urlshortener.service;

import com.example.urlshortener.model.UrlMapping;

public interface UrlService {
    UrlMapping shortenUrl(String longUrl, Integer expiryDays);
    UrlMapping getOriginalUrl(String shortCode);
}
