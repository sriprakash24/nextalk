package com.nextalk.notificationservice.service;

import com.nextalk.notificationservice.dto.ChatEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * All Redis reads/writes for unread counters and online status live here.
 *
 * Key patterns:
 *   unread:{userId}:{roomId}  -> integer counter, no expiry
 *   online:{userId}           -> presence marker with a short TTL
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private static final String UNREAD_PREFIX = "unread:";
    private static final String ONLINE_PREFIX = "online:";

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${notification.online.ttl-seconds:60}")
    private long onlineTtlSeconds;

    public NotificationService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Called by the Kafka consumer for every chat-events message.
     * Increments the unread counter for every member except the sender.
     */
    public void handleChatEvent(ChatEvent event) {
        if (event.getMemberIds() == null) {
            log.warn("Received chat-event with no memberIds: {}", event.getMessageId());
            return;
        }

        for (String memberId : event.getMemberIds()) {
            if (memberId.equals(event.getSenderId())) {
                continue; // sender doesn't need an unread badge for their own message
            }
            String key = unreadKey(memberId, event.getRoomId());
            redisTemplate.opsForValue().increment(key);
        }
    }

    /**
     * Returns { roomId: unreadCount } for every room the user has unread
     * messages in.
     */
    public Map<String, Integer> getUnreadCounts(String userId) {
        Map<String, Integer> result = new LinkedHashMap<>();
        String pattern = UNREAD_PREFIX + userId + ":*";

        Set<String> keys = redisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) {
            return result;
        }

        for (String key : keys) {
            String roomId = key.substring((UNREAD_PREFIX + userId + ":").length());
            String value = redisTemplate.opsForValue().get(key);
            result.put(roomId, value == null ? 0 : Integer.parseInt(value));
        }
        return result;
    }

    /**
     * Called when a user opens a room - resets their unread counter for it.
     */
    public void markRoomAsRead(String userId, String roomId) {
        redisTemplate.delete(unreadKey(userId, roomId));
    }

    /**
     * Refreshes the user's online TTL key. Frontend should call this
     * periodically (e.g. every 30s) while the user is active.
     */
    public void markOnline(String userId) {
        String key = ONLINE_PREFIX + userId;
        redisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(onlineTtlSeconds));
    }

    public boolean isOnline(String userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(ONLINE_PREFIX + userId));
    }

    private String unreadKey(String userId, String roomId) {
        return UNREAD_PREFIX + userId + ":" + roomId;
    }
}
