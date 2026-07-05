package com.nextalk.chatservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    private String id;

    private String name;

    @Builder.Default
    private RoomType type = RoomType.PRIVATE;

    @Builder.Default
    private List<String> memberIds = new java.util.ArrayList<>();

    private String createdBy;

    private LocalDateTime createdAt;

    /** Denormalized preview of the last message, so the room list doesn't need a join to messages. */
    private String lastMessage;

    private LocalDateTime lastMessageAt;

    public enum RoomType {
        PRIVATE, GROUP
    }
}
