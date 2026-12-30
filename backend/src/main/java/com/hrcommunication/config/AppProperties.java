package com.hrcommunication.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Typed access to the "app" section of application.yml. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Mail mail, Ai ai) {

    public record Jwt(String secret, long expirationMinutes) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Mail(boolean enabled, String from) {
    }

    public record Ai(String provider, String apiKey, String model, String baseUrl) {
    }
}
