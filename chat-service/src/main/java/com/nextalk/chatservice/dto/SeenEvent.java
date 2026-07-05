package com.nextalk.chatservice.dto;

import lombok.Data;

@Data
public class SeenEvent {
    private String messageId;
    private String userId;
}
