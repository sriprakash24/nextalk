package com.nextalk.chatservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Published to the "chat-events" Kafka topic on every new message.
 * Notification Service (Module 6) consumes this to push notifications
 * to room members who aren't actively viewing the room.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatEvent {
    private String messageId;
    private String roomId;
    private String senderId;
    private List<String> memberIds;
}
