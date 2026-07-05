package com.nextalk.chatservice.service;

import com.nextalk.chatservice.dto.ChatEvent;
import com.nextalk.chatservice.dto.ChatMessageRequest;
import com.nextalk.chatservice.dto.MessageResponse;
import com.nextalk.chatservice.model.Message;
import com.nextalk.chatservice.model.Room;
import com.nextalk.chatservice.repository.MessageRepository;
import com.nextalk.chatservice.repository.RoomRepository;
import com.nextalk.chatservice.util.MessageEncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;
    private final MessageEncryptionUtil encryptionUtil;
    private final SimpMessagingTemplate messagingTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String CHAT_EVENTS_TOPIC = "chat-events";

    /**
     * /app/chat.send handler flow: encrypt → save to MongoDB → broadcast
     * plaintext to /topic/room/{roomId} → publish event to Kafka.
     */
    public void sendMessage(ChatMessageRequest request) {
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + request.getRoomId()));

        String encryptedContent = encryptionUtil.encrypt(request.getContent());

        Message message = Message.builder()
                .roomId(request.getRoomId())
                .senderId(request.getSenderId())
                .senderName(request.getSenderName())
                .content(encryptedContent)
                .type(request.getType() == null ? Message.MessageType.TEXT : request.getType())
                .createdAt(LocalDateTime.now())
                .build();

        Message saved = messageRepository.save(message);

        // Update room preview so the room list doesn't need to join to messages
        room.setLastMessage(request.getContent());
        room.setLastMessageAt(saved.getCreatedAt());
        roomRepository.save(room);

        // Broadcast the DECRYPTED message — the wire between Chat Service and
        // React is already TLS-secured (Level 1), encryption-at-rest is a
        // separate concern from transport security.
        MessageResponse response = MessageResponse.fromEntity(saved, request.getContent());
        messagingTemplate.convertAndSend("/topic/room/" + request.getRoomId(), response);

        publishChatEvent(saved, room);
    }

    public void markSeen(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found: " + messageId));

        if (!message.getSeenBy().contains(userId)) {
            message.getSeenBy().add(userId);
            messageRepository.save(message);
        }

        messagingTemplate.convertAndSend("/topic/seen/" + message.getRoomId(), message);
    }

    public List<Room> getRoomsForUser(String userId) {
        return roomRepository.findByMemberIdsContainingOrderByLastMessageAtDesc(userId);
    }

    public Room createRoom(Room room) {
        room.setCreatedAt(LocalDateTime.now());
        return roomRepository.save(room);
    }

    public Page<MessageResponse> getRoomMessages(String roomId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findByRoomIdOrderByCreatedAtDesc(roomId, pageable);

        return messages.map(m -> MessageResponse.fromEntity(m, encryptionUtil.decrypt(m.getContent())));
    }

    private void publishChatEvent(Message message, Room room) {
        ChatEvent event = ChatEvent.builder()
                .messageId(message.getId())
                .roomId(message.getRoomId())
                .senderId(message.getSenderId())
                .memberIds(room.getMemberIds())
                .build();

        kafkaTemplate.send(CHAT_EVENTS_TOPIC, message.getRoomId(), event);
    }
}
