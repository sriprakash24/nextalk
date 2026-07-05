package com.nextalk.notificationservice.dto;

import java.util.List;

/**
 * Mirrors the JSON payload Chat Service publishes to the "chat-events"
 * Kafka topic on every new message:
 * { messageId, roomId, senderId, memberIds: [] }
 */
public class ChatEvent {

    private String messageId;
    private String roomId;
    private String senderId;
    private List<String> memberIds;

    public ChatEvent() {
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public List<String> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<String> memberIds) {
        this.memberIds = memberIds;
    }
}
