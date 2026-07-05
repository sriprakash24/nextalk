package com.nextalk.aiservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nextalk.aiservice.client.GroqClient;
import com.nextalk.aiservice.dto.MessageDto;
import com.nextalk.aiservice.dto.SummarizeRequest;
import com.nextalk.aiservice.dto.TranscribeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for all AI features. Every method builds a prompt for
 * the same underlying LLaMA 3 (or Whisper, for audio) model via GroqClient
 * and shapes the raw reply into the format the frontend expects.
 */
@Service
public class AIService {

    private final GroqClient groqClient;
    private final ObjectMapper objectMapper;

    @Value("${voice.summary-word-threshold:40}")
    private int summaryWordThreshold;

    public AIService(GroqClient groqClient, ObjectMapper objectMapper) {
        this.groqClient = groqClient;
        this.objectMapper = objectMapper;
    }

    public Mono<String> summarize(SummarizeRequest request) {
        String conversation = request.getMessages().stream()
                .map(this::formatMessage)
                .collect(Collectors.joining("\n"));

        return summarizeText(conversation);
    }

    /**
     * Also used internally by transcribe() to auto-summarize long voice
     * notes - same prompt pattern, just fed plain text instead of a
     * formatted conversation.
     */
    public Mono<String> summarizeText(String text) {
        String prompt = "Summarize this in 3-4 bullet points. "
                + "Be concise and only return the bullet points, no preamble.\n\n"
                + "Text:\n" + text;

        return groqClient.complete(prompt);
    }

    /**
     * Forwards the audio file to Groq Whisper for transcription. If the
     * resulting transcript is longer than the configured word threshold,
     * it's also run back through summarizeText() and both fields are
     * returned together.
     */
    public Mono<TranscribeResponse> transcribe(FilePart audioFile) {
        String fileName = audioFile.filename() != null && !audioFile.filename().isBlank()
                ? audioFile.filename()
                : "voice-note.webm";
        String contentType = audioFile.headers().getContentType() != null
                ? audioFile.headers().getContentType().toString()
                : null;

        return readAllBytes(audioFile)
                .flatMap(bytes -> groqClient.transcribe(bytes, fileName, contentType))
                .flatMap(transcript -> {
                    int wordCount = transcript.isBlank() ? 0 : transcript.trim().split("\\s+").length;
                    if (wordCount > summaryWordThreshold) {
                        return summarizeText(transcript)
                                .map(summary -> new TranscribeResponse(transcript, summary));
                    }
                    return Mono.just(new TranscribeResponse(transcript, null));
                });
    }

    private Mono<byte[]> readAllBytes(FilePart filePart) {
        return DataBufferUtils.join(filePart.content())
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                });
    }

    public Mono<String> analyzeSentiment(String text) {
        String prompt = "Analyze the sentiment of this message. "
                + "Reply ONLY with one word: POSITIVE, NEUTRAL, or FRUSTRATED. No punctuation, no explanation.\n\n"
                + "Message: \"" + text + "\"";

        return groqClient.complete(prompt)
                .map(this::normalizeSentiment);
    }

    public Mono<List<String>> smartReply(String lastMessage) {
        String prompt = "Given this incoming chat message, give exactly 3 short reply suggestions "
                + "as a JSON array of strings. No explanation, no markdown, only the JSON array.\n\n"
                + "Message: \"" + lastMessage + "\"";

        return groqClient.complete(prompt)
                .map(this::parseSuggestions);
    }

    public Mono<String> translate(String text, String targetLanguage) {
        String prompt = "Translate this text to " + targetLanguage + ". "
                + "Return only the translated text, nothing else.\n\n"
                + "Text: \"" + text + "\"";

        return groqClient.complete(prompt);
    }

    private String formatMessage(MessageDto message) {
        return message.getSender() + ": " + message.getContent();
    }

    private String normalizeSentiment(String raw) {
        String cleaned = raw.trim().toUpperCase().replaceAll("[^A-Z]", "");
        if (cleaned.contains("POSITIVE")) return "POSITIVE";
        if (cleaned.contains("FRUSTRATED")) return "FRUSTRATED";
        if (cleaned.contains("NEUTRAL")) return "NEUTRAL";
        return "NEUTRAL";
    }

    @SuppressWarnings("unchecked")
    private List<String> parseSuggestions(String raw) {
        String cleaned = raw.trim()
                .replaceAll("^```json", "")
                .replaceAll("^```", "")
                .replaceAll("```$", "")
                .trim();
        try {
            List<String> suggestions = objectMapper.readValue(cleaned, List.class);
            return suggestions;
        } catch (Exception e) {
            // Fallback: model didn't return clean JSON - split on newlines instead.
            return Arrays.stream(cleaned.split("\n"))
                    .map(line -> line.replaceAll("^[\\-\\d.\\s\"]+", "").replaceAll("[\",]+$", "").trim())
                    .filter(line -> !line.isBlank())
                    .limit(3)
                    .collect(Collectors.toList());
        }
    }
}
