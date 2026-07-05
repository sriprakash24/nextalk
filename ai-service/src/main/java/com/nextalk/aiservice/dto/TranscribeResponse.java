package com.nextalk.aiservice.dto;

public class TranscribeResponse {

    private String transcript;
    private String summary; // null when the transcript is short enough not to need one

    public TranscribeResponse() {
    }

    public TranscribeResponse(String transcript, String summary) {
        this.transcript = transcript;
        this.summary = summary;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
