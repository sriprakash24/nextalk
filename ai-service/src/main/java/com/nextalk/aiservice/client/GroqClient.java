package com.nextalk.aiservice.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nextalk.aiservice.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Thin wrapper around Groq's OpenAI-compatible chat completions endpoint.
 * Every AI feature in this service (summarize, sentiment, smart reply,
 * translate) reuses this single method with a different prompt.
 */
@Component
public class GroqClient {

    private static final Logger log = LoggerFactory.getLogger(GroqClient.class);

    private final WebClient groqWebClient;
    private final ObjectMapper objectMapper;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.model}")
    private String model;

    @Value("${groq.api.transcription-url}")
    private String transcriptionUrl;

    @Value("${groq.api.whisper-model}")
    private String whisperModel;

    public GroqClient(WebClient groqWebClient, ObjectMapper objectMapper) {
        this.groqWebClient = groqWebClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Sends a single user-role prompt to Groq and returns the plain text
     * content of the model's reply.
     */
    public Mono<String> complete(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return Mono.error(new AiServiceException(
                    "GROQ_API_KEY is not set. Export it as an environment variable before starting ai-service."));
        }

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.4
        );

        return groqWebClient.post()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::extractContent)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    log.error("Groq API call failed: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
                    return new AiServiceException(
                            "Groq API call failed with status " + ex.getStatusCode() + ": " + ex.getResponseBodyAsString());
                });
    }

    /**
     * Sends an audio file to Groq's Whisper transcription endpoint and
     * returns the plain-text transcript.
     */
    public Mono<String> transcribe(byte[] audioBytes, String fileName, String contentType) {
        if (apiKey == null || apiKey.isBlank()) {
            return Mono.error(new AiServiceException(
                    "GROQ_API_KEY is not set. Export it as an environment variable before starting ai-service."));
        }

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(audioBytes) {
                    @Override
                    public String getFilename() {
                        return fileName;
                    }
                })
                .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM);
        builder.part("model", whisperModel);

        return groqWebClient.post()
                .uri(URI.create(transcriptionUrl))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(String.class)
                .map(this::extractTranscript)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    log.error("Groq Whisper call failed: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
                    return new AiServiceException(
                            "Groq Whisper call failed with status " + ex.getStatusCode() + ": " + ex.getResponseBodyAsString());
                });
    }

    private String extractTranscript(String rawJson) {
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode textNode = root.path("text");
            if (textNode.isMissingNode()) {
                throw new AiServiceException("Groq Whisper response contained no text field: " + rawJson);
            }
            return textNode.asText().trim();
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse Groq Whisper response: " + rawJson, e);
        }
    }

    private String extractContent(String rawJson) {
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new AiServiceException("Groq response contained no choices: " + rawJson);
            }
            return choices.get(0).path("message").path("content").asText().trim();
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse Groq response: " + rawJson, e);
        }
    }
}
