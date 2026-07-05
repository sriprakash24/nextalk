package com.nextalk.aiservice.dto;

import jakarta.validation.constraints.NotBlank;

public class MessageDto {

    @NotBlank
    private String sender;

    @NotBlank
    private String content;

    public MessageDto() {
    }

    public MessageDto(String sender, String content) {
        this.sender = sender;
        this.content = content;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
