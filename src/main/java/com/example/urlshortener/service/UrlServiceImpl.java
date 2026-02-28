package com.example.urlshortener.service;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.repository.UrlRepository;
import com.example.urlshortener.util.Base62Encoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UrlServiceImpl implements UrlService {

    private final UrlRepository repository;

    public UrlServiceImpl(UrlRepository repository) {
        this.repository = repository;
    }

    @Override
    public UrlMapping shortenUrl(String longUrl, Integer expiryDays) {
        UrlMapping url = new UrlMapping();
        url.setLongUrl(longUrl);
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiryDate(LocalDateTime.now().plusDays(expiryDays != null ? expiryDays : 30));

        repository.save(url);

        String shortCode = Base62Encoder.encode(url.getId());
        url.setShortCode(shortCode);

        return repository.save(url);
    }

    @Override
    public UrlMapping getOriginalUrl(String shortCode) {
        UrlMapping url = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));

        if (url.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("URL expired");
        }

        url.setClickCount(url.getClickCount() + 1);
        repository.save(url);

        return url;
    }
}
