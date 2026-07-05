package com.nextalk.chatservice.controller;

import com.nextalk.chatservice.dto.ChatMessageRequest;
import com.nextalk.chatservice.dto.SeenEvent;
import com.nextalk.chatservice.dto.TypingEvent;
import com.nextalk.chatservice.service.ChatService;
import com.nextalk.chatservice.service.TypingService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

/**
 * Handles messages a client sends TO the server over STOMP (destinations
 * prefixed /app — see WebSocketConfig). Broadcasts back out to /topic/**
 * happen inside ChatService / TypingService, not here.
 */
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final TypingService typingService;

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageRequest request) {
        chatService.sendMessage(request);
    }

    @MessageMapping("/chat.typing")
    public void typing(TypingEvent event) {
        typingService.handleTyping(event);
    }

    @MessageMapping("/chat.seen")
    public void seen(SeenEvent event) {
        chatService.markSeen(event.getMessageId(), event.getUserId());
    }
}
