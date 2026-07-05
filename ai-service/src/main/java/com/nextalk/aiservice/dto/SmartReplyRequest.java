package com.nextalk.aiservice.dto;

import jakarta.validation.constraints.NotBlank;

public class SmartReplyRequest {

    @NotBlank
    private String lastMessage;

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }
}
