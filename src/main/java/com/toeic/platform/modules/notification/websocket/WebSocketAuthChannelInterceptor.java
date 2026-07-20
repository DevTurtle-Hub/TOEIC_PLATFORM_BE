package com.toeic.platform.modules.notification.websocket;

import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.common.security.JwtService;
import com.toeic.platform.modules.auth.constant.AuthConstant;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    public static final String USER_ID_ATTRIBUTE = "WS_USER_ID";
    public static final String USER_EMAIL_ATTRIBUTE = "WS_USER_EMAIL";
    public static final String USER_ROLE_ATTRIBUTE = "WS_USER_ROLE";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        if (StompCommand.CONNECT != accessor.getCommand()) {
            return restoreUserFromSession(accessor)
                    ? MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders())
                    : message;
        }

        String authorization = resolveAuthorization(accessor);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(AuthConstant.Token.BEARER_PREFIX)) {
            throw new AccessDeniedException("Missing WebSocket access token.");
        }

        String token = authorization.substring(AuthConstant.Token.BEARER_PREFIX.length());
        String jwtId = jwtService.extractClaim(token, claims -> claims.getId());
        if (jwtId != null && jwtService.isTokenBlacklisted(jwtId)) {
            throw new AccessDeniedException("WebSocket access token was revoked.");
        }

        String email = jwtService.extractUsername(token);
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(email);
        if (!jwtService.isTokenValid(token, userDetails)) {
            throw new AccessDeniedException("Invalid WebSocket access token.");
        }

        WebSocketUserPrincipal principal = new WebSocketUserPrincipal(
                userDetails.getUserId(),
                userDetails.getUsername(),
                userDetails.getUser().getRole()
        );
        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes != null) {
            sessionAttributes.put(USER_ID_ATTRIBUTE, principal.getUserId());
            sessionAttributes.put(USER_EMAIL_ATTRIBUTE, principal.getEmail());
            sessionAttributes.put(USER_ROLE_ATTRIBUTE, principal.getRole());
        }
        accessor.setUser(principal);
        return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
    }

    private boolean restoreUserFromSession(StompHeaderAccessor accessor) {
        if (accessor.getUser() != null) {
            return false;
        }

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes == null) {
            return false;
        }

        Object userId = sessionAttributes.get(USER_ID_ATTRIBUTE);
        Object email = sessionAttributes.get(USER_EMAIL_ATTRIBUTE);
        Object role = sessionAttributes.get(USER_ROLE_ATTRIBUTE);
        if (userId instanceof Integer id && email instanceof String userEmail && role instanceof UserRole userRole) {
            accessor.setUser(new WebSocketUserPrincipal(id, userEmail, userRole));
            return true;
        }
        return false;
    }

    private String resolveAuthorization(StompHeaderAccessor accessor) {
        String authorization = accessor.getFirstNativeHeader(AuthConstant.Token.HEADER_AUTHORIZATION);
        if (StringUtils.hasText(authorization)) {
            return authorization;
        }

        String accessToken = accessor.getFirstNativeHeader("access_token");
        if (StringUtils.hasText(accessToken)) {
            return accessToken.startsWith(AuthConstant.Token.BEARER_PREFIX)
                    ? accessToken
                    : AuthConstant.Token.BEARER_PREFIX + accessToken;
        }

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        Object handshakeAuthorization = sessionAttributes == null
                ? null
                : sessionAttributes.get(JwtHandshakeInterceptor.AUTHORIZATION_ATTRIBUTE);
        return handshakeAuthorization instanceof String ? (String) handshakeAuthorization : null;
    }
}
