package com.example.security.configs;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class AppConfig {

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.api-key}")
    private String apiKey;

    @Value("${app.base}")
    private String base;

    @Value("${app.symbol}")
    private String symbol;

    @Value("${app.admin-email}")
    private String admin;
}
