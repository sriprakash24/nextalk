package com.nextalk.chatservice.dto;

import lombok.Data;

@Data
public class TypingEvent {
    private String roomId;
    private String userId;
    private String username;
    private boolean typing;
}
