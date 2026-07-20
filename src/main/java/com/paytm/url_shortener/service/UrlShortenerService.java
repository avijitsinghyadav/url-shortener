package com.paytm.url_shortener.service;

import com.paytm.url_shortener.dto.ShortenRequest;
import com.paytm.url_shortener.dto.ShortenResponse;

public interface UrlShortenerService {

    ShortenResponse shortenUrl(ShortenRequest request);

    String getOriginalUrl(String shortCode);

}