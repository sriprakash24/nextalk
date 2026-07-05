package com.nextalk.notificationservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nextalk.notificationservice.dto.ChatEvent;
import com.nextalk.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public KafkaConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${notification.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onChatEvent(String message) {
        try {
            ChatEvent event = objectMapper.readValue(message, ChatEvent.class);
            log.info("Consumed chat-event: messageId={}, roomId={}, senderId={}",
                    event.getMessageId(), event.getRoomId(), event.getSenderId());
            notificationService.handleChatEvent(event);
        } catch (Exception e) {
            // Never let a malformed event kill the listener container.
            log.error("Failed to process chat-event payload: {}", message, e);
        }
    }
}
