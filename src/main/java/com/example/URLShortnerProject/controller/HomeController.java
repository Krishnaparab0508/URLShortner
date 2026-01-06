package com.example.URLShortnerProject.controller;

import com.example.URLShortnerProject.dto.ShortenUrlRequest;
import com.example.URLShortnerProject.dto.ShortenUrlResponse;
import com.example.URLShortnerProject.entity.ShortUrl;
import com.example.URLShortnerProject.service.UrlShortenerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Optional;

@Controller
public class HomeController {
    
    @Autowired
    private UrlShortenerService urlShortenerService;
    
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("request", new ShortenUrlRequest());
        return "index";
    }
    
    @PostMapping("/shorten")
    public String shortenUrl(@Valid @ModelAttribute("request") ShortenUrlRequest request,
                           BindingResult result, Model model, HttpServletRequest httpRequest) {
        if (result.hasErrors()) {
            return "index";
        }
        
        ShortUrl shortUrl = urlShortenerService.createShortUrl(request.getUrl());
        String baseUrl = httpRequest.getScheme() + "://" + httpRequest.getServerName() + ":" + httpRequest.getServerPort();
        
        ShortenUrlResponse response = new ShortenUrlResponse(
            shortUrl.getShortCode(),
            baseUrl + "/" + shortUrl.getShortCode(),
            shortUrl.getOriginalUrl(),
            shortUrl.getCreatedAt(),
            shortUrl.getExpiresAt()
        );
        
        model.addAttribute("response", response);
        model.addAttribute("request", new ShortenUrlRequest());
        return "index";
    }
    
    @GetMapping("/{shortCode}")
    public String redirect(@PathVariable String shortCode) {
        Optional<String> originalUrl = urlShortenerService.getOriginalUrl(shortCode);
        if (originalUrl.isPresent()) {
            return "redirect:" + originalUrl.get();
        }
        return "redirect:/";
    }
}