package com.nextalk.chatservice.controller;

import com.nextalk.chatservice.dto.CreateRoomRequest;
import com.nextalk.chatservice.dto.MessageResponse;
import com.nextalk.chatservice.model.Room;
import com.nextalk.chatservice.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * X-User-Id arrives already validated by the Gateway (same pattern as
 * User Service's HeaderAuthenticationFilter).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RoomController {

    private final ChatService chatService;

    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getRooms(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(chatService.getRoomsForUser(userId));
    }

    @PostMapping("/rooms")
    public ResponseEntity<Room> createRoom(@RequestHeader("X-User-Id") String userId,
                                            @RequestBody CreateRoomRequest request) {
        Room room = Room.builder()
                .name(request.getName())
                .type(request.getType() == null ? Room.RoomType.PRIVATE : request.getType())
                .memberIds(request.getMemberIds())
                .createdBy(userId)
                .build();

        return ResponseEntity.ok(chatService.createRoom(room));
    }

    @GetMapping("/rooms/{id}/messages")
    public ResponseEntity<Page<MessageResponse>> getMessages(
            @PathVariable("id") String roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(chatService.getRoomMessages(roomId, page, size));
    }

    @PutMapping("/messages/{id}/seen")
    public ResponseEntity<Void> markSeen(@PathVariable("id") String messageId,
                                          @RequestHeader("X-User-Id") String userId) {
        chatService.markSeen(messageId, userId);
        return ResponseEntity.ok().build();
    }
}
