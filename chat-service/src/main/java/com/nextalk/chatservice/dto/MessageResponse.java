package com.nextalk.chatservice.dto;

import com.nextalk.chatservice.model.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {
    private String id;
    private String roomId;
    private String senderId;
    private String senderName;
    private String content; // decrypted plaintext
    private Message.MessageType type;
    private String sentiment;
    private List<String> seenBy;
    private List<String> deliveredTo;
    private LocalDateTime createdAt;

    public static MessageResponse fromEntity(Message message, String decryptedContent) {
        return MessageResponse.builder()
                .id(message.getId())
                .roomId(message.getRoomId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .content(decryptedContent)
                .type(message.getType())
                .sentiment(message.getSentiment())
                .seenBy(message.getSeenBy())
                .deliveredTo(message.getDeliveredTo())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
