package com.hrcommunication.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrcommunication.config.AppProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Optional connection to a language model. OpenAI, Gemini and Ollama all accept the same
 * "chat completions" request, so one client covers the three.
 */
@Component
public class LanguageModelClient {

    private static final Map<String, String> DEFAULT_URLS = Map.of(
            "openai", "https://api.openai.com/v1",
            "gemini", "https://generativelanguage.googleapis.com/v1beta/openai",
            "ollama", "http://localhost:11434/v1");

    private final ObjectMapper objectMapper;
    private final String model;
    private final RestClient restClient;

    public LanguageModelClient(AppProperties properties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        AppProperties.Ai ai = properties.ai();
        String provider = ai.provider().strip().toLowerCase(Locale.ROOT);
        this.model = ai.model();
        if (provider.equals("local")) {
            this.restClient = null;
            return;
        }
        if (!DEFAULT_URLS.containsKey(provider)) {
            throw new IllegalStateException("AI_PROVIDER must be local, openai, gemini or ollama");
        }
        if (!StringUtils.hasText(model)) {
            throw new IllegalStateException("Set AI_MODEL to the model name when AI_PROVIDER is " + provider);
        }
        SimpleClientHttpRequestFactory http = new SimpleClientHttpRequestFactory();
        http.setConnectTimeout(Duration.ofSeconds(5));
        http.setReadTimeout(Duration.ofSeconds(40));
        RestClient.Builder builder = RestClient.builder()
                .requestFactory(http)
                .baseUrl(StringUtils.hasText(ai.baseUrl()) ? ai.baseUrl() : DEFAULT_URLS.get(provider));
        if (StringUtils.hasText(ai.apiKey())) {
            builder.defaultHeader("Authorization", "Bearer " + ai.apiKey());
        }
        this.restClient = builder.build();
    }

    public boolean isEnabled() {
        return restClient != null;
    }

    /** Throws an exception when the service cannot be reached or gives no answer. */
    public String ask(String instructions, String question) {
        Map<String, Object> body = Map.of("model", model, "messages", List.of(
                new Message("system", instructions),
                new Message("user", question)));
        ChatCompletion result = restClient.post().uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(toJson(body))
                .retrieve()
                .body(ChatCompletion.class);
        if (result == null || result.choices() == null || result.choices().isEmpty()
                || !StringUtils.hasText(result.choices().getFirst().message().content())) {
            throw new IllegalStateException("The language model returned no answer");
        }
        return result.choices().getFirst().message().content().strip();
    }

    /** Bytes have a known length. Some servers refuse requests without a Content-Length header. */
    private byte[] toJson(Object body) {
        try {
            return objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not write the request", e);
        }
    }

    record Message(String role, String content) {
    }

    record Choice(Message message) {
    }

    record ChatCompletion(List<Choice> choices) {
    }
}
