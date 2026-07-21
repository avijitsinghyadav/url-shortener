package com.paytm.url_shortener.service;

import com.paytm.url_shortener.dto.ShortenRequest;
import com.paytm.url_shortener.dto.ShortenResponse;
import com.paytm.url_shortener.entity.UrlMapping;
import com.paytm.url_shortener.exception.AliasAlreadyExistsException;
import com.paytm.url_shortener.exception.ResourceNotFoundException;
import com.paytm.url_shortener.repository.UrlMappingRepository;
import com.paytm.url_shortener.util.Base62Encoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private static final Logger logger =
        LoggerFactory.getLogger(UrlShortenerServiceImpl.class);

    private final UrlMappingRepository repository;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerServiceImpl(UrlMappingRepository repository) {
        this.repository = repository;
    }

    @Override
    public ShortenResponse shortenUrl(ShortenRequest request) {

        logger.info("Creating short URL for {}", request.getUrl());

        validateUrl(request.getUrl());

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(request.getUrl())
                .createdAt(LocalDateTime.now())
                .build();

        String shortCode;

        // Custom Alias
        if (request.getAlias() != null && !request.getAlias().isBlank()) {

            if (repository.existsByShortCode(request.getAlias())) {
                logger.warn("Alias '{}' already exists", request.getAlias());
                throw new AliasAlreadyExistsException("Alias already exists");
            }

            shortCode = request.getAlias();
            mapping.setShortCode(shortCode);

            repository.save(mapping);
            logger.info("Custom alias '{}' created for '{}'",
        shortCode,
        request.getUrl());
        } else {

            // Save first to generate database ID
            mapping = repository.save(mapping);

            shortCode = Base62Encoder.encode(mapping.getId());
            logger.info("Generated short code '{}' for URL '{}'",
             shortCode, request.getUrl());

            mapping.setShortCode(shortCode);

            repository.save(mapping);
            logger.info("Short URL '{}' created successfully", shortCode);
        }

        return new ShortenResponse(baseUrl + "/" + shortCode);
    }

    @Override
    public String getOriginalUrl(String shortCode) {
        logger.info("Redirect request received for short code '{}'", shortCode);

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Short URL not found"));

        logger.info("Redirecting '{}' to '{}'",
        shortCode,
        mapping.getOriginalUrl());

        return mapping.getOriginalUrl();
    }

    private void validateUrl(String url) {

        try {

            URI uri = new URI(url);

            if (uri.getScheme() == null ||
                    !(uri.getScheme().equalsIgnoreCase("http")
                            || uri.getScheme().equalsIgnoreCase("https"))) {

                throw new IllegalArgumentException("Only HTTP/HTTPS URLs are allowed");
            }

            if (uri.getHost() == null) {
                throw new IllegalArgumentException("Invalid URL");
            }

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }
}