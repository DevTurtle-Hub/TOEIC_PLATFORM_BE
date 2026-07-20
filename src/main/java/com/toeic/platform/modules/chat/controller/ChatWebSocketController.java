package com.toeic.platform.modules.chat.controller;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.chat.dto.request.ChatMessageSendRequest;
import com.toeic.platform.modules.chat.dto.request.ChatTypingRequest;
import com.toeic.platform.modules.chat.service.ChatService;
import com.toeic.platform.modules.notification.websocket.WebSocketAuthChannelInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;

    @MessageMapping("/chat/send")
    public void sendMessage(
            @Payload ChatMessageSendRequest request,
            Principal principal,
            SimpMessageHeaderAccessor accessor
    ) {
        chatService.sendMessage(request, resolveUserId(principal, accessor));
    }

    @MessageMapping("/chat/typing")
    public void sendTyping(
            @Payload ChatTypingRequest request,
            Principal principal,
            SimpMessageHeaderAccessor accessor
    ) {
        chatService.sendTyping(request, resolveUserId(principal, accessor));
    }

    private Integer resolveUserId(Principal principal, SimpMessageHeaderAccessor accessor) {
        if (principal == null || principal.getName() == null) {
            return resolveUserIdFromSession(accessor);
        }
        return Integer.valueOf(principal.getName());
    }

    private Integer resolveUserIdFromSession(SimpMessageHeaderAccessor accessor) {
        Map<String, Object> sessionAttributes = accessor == null ? null : accessor.getSessionAttributes();
        Object userId = sessionAttributes == null
                ? null
                : sessionAttributes.get(WebSocketAuthChannelInterceptor.USER_ID_ATTRIBUTE);
        if (userId instanceof Integer id) {
            return id;
        }
        throw new AppException(ErrorCode.UNAUTHENTICATED);
    }
}
