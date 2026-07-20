package com.paytm.url_shortener.service;

import com.paytm.url_shortener.dto.ShortenRequest;
import com.paytm.url_shortener.dto.ShortenResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    @Override
    public ShortenResponse shortenUrl(ShortenRequest request) {
        return null;
    }

    @Override
    public String getOriginalUrl(String shortCode) {
        return null;
    }
}