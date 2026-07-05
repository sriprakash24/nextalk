package com.nextalk.chatservice.service;

import com.nextalk.chatservice.dto.TypingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Typing events fire every 1-2 seconds per user while someone is typing.
 * Redis stores only a short-lived "is typing" flag per user+room (auto-expires
 * in 5s so a closed tab doesn't leave a stuck "typing..." indicator), while the
 * actual real-time push to browsers still goes over the existing STOMP broker.
 */
@Service
@RequiredArgsConstructor
public class TypingService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    private static final Duration TYPING_TTL = Duration.ofSeconds(5);

    public void handleTyping(TypingEvent event) {
        String key = typingKey(event.getRoomId(), event.getUserId());

        if (event.isTyping()) {
            redisTemplate.opsForValue().set(key, "true", TYPING_TTL);
        } else {
            redisTemplate.delete(key);
        }

        messagingTemplate.convertAndSend("/topic/typing/" + event.getRoomId(), event);
    }

    private String typingKey(String roomId, String userId) {
        return "typing:" + roomId + ":" + userId;
    }
}
