package com.nextalk.aiservice.controller;

import com.nextalk.aiservice.dto.*;
import com.nextalk.aiservice.service.AIService;
import jakarta.validation.Valid;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/summarize")
    public Mono<SummaryResponse> summarize(@Valid @RequestBody SummarizeRequest request) {
        return aiService.summarize(request)
                .map(SummaryResponse::new);
    }

    @PostMapping("/sentiment")
    public Mono<SentimentResponse> sentiment(@Valid @RequestBody SentimentRequest request) {
        return aiService.analyzeSentiment(request.getText())
                .map(SentimentResponse::new);
    }

    @PostMapping("/smartreply")
    public Mono<SmartReplyResponse> smartReply(@Valid @RequestBody SmartReplyRequest request) {
        return aiService.smartReply(request.getLastMessage())
                .map(SmartReplyResponse::new);
    }

    @PostMapping("/translate")
    public Mono<TranslateResponse> translate(@Valid @RequestBody TranslateRequest request) {
        return aiService.translate(request.getText(), request.getTargetLanguage())
                .map(TranslateResponse::new);
    }

    /**
     * Module 7b - Voice Notes. Accepts a recorded audio blob (webm/mp3/wav),
     * forwards it to Groq Whisper, and auto-summarizes if the transcript
     * is long enough to warrant one.
     */
    @PostMapping(value = "/transcribe", consumes = "multipart/form-data")
    public Mono<TranscribeResponse> transcribe(@RequestPart("file") FilePart file) {
        return aiService.transcribe(file);
    }
}
