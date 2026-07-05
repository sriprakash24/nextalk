package com.nextalk.aiservice.dto;

public class SentimentResponse {

    private String sentiment;

    public SentimentResponse() {
    }

    public SentimentResponse(String sentiment) {
        this.sentiment = sentiment;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }
}
