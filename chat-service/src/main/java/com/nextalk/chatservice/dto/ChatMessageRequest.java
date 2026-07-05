package com.nextalk.chatservice.dto;

import com.nextalk.chatservice.model.Message;
import lombok.Data;

@Data
public class ChatMessageRequest {
    private String roomId;
    private String senderId;
    private String senderName;
    private String content;
    private Message.MessageType type;
}
