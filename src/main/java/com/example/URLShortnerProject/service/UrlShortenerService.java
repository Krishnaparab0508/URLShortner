package com.example.URLShortnerProject.service;

import com.example.URLShortnerProject.entity.ShortUrl;
import com.example.URLShortnerProject.repository.ShortUrlRepository;
import com.example.URLShortnerProject.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UrlShortenerService {
    
    @Autowired
    private ShortUrlRepository shortUrlRepository;
    
    @Autowired
    private ShortCodeGenerator shortCodeGenerator;
    
    @Transactional
    public ShortUrl createShortUrl(String originalUrl) {
        Optional<ShortUrl> existing = shortUrlRepository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        String shortCode;
        do {
            shortCode = shortCodeGenerator.generateShortCode();
        } while (shortUrlRepository.findByShortCode(shortCode).isPresent());
        
        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);
        
        return shortUrlRepository.save(shortUrl);
    }
    
    public Optional<String> getOriginalUrl(String shortCode) {
        return shortUrlRepository.findByShortCode(shortCode)
                .map(ShortUrl::getOriginalUrl);
    }
}