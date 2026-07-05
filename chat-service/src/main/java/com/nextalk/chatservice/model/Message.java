package com.nextalk.chatservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    @Id
    private String id;

    private String roomId;

    private String senderId;

    private String senderName;

    /** Stored as AES-256/GCM ciphertext (Base64). Decrypted only when returned to the client. */
    private String content;

    @Builder.Default
    private MessageType type = MessageType.TEXT;

    /** Populated later by AI Service (Module 5) — e.g. POSITIVE/NEUTRAL/NEGATIVE. Null until analyzed. */
    private String sentiment;

    @Builder.Default
    private List<String> seenBy = new java.util.ArrayList<>();

    @Builder.Default
    private List<String> deliveredTo = new java.util.ArrayList<>();

    private LocalDateTime createdAt;

    public enum MessageType {
        TEXT, IMAGE, FILE
    }
}
