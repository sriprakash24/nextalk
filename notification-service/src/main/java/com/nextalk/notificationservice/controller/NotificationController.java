package com.nextalk.notificationservice.controller;

import com.nextalk.notificationservice.dto.OnlineStatusResponse;
import com.nextalk.notificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/unread")
    public ResponseEntity<Map<String, Integer>> getUnreadCounts(@RequestHeader(USER_ID_HEADER) String userId) {
        return ResponseEntity.ok(notificationService.getUnreadCounts(userId));
    }

    @DeleteMapping("/unread/{roomId}")
    public ResponseEntity<Void> markRoomAsRead(@RequestHeader(USER_ID_HEADER) String userId,
                                                @PathVariable String roomId) {
        notificationService.markRoomAsRead(userId, roomId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/online")
    public ResponseEntity<OnlineStatusResponse> markOnline(@RequestHeader(USER_ID_HEADER) String userId) {
        notificationService.markOnline(userId);
        return ResponseEntity.ok(new OnlineStatusResponse(userId, true));
    }
}
