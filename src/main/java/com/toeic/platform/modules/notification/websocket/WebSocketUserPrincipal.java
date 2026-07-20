package com.toeic.platform.modules.notification.websocket;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.security.Principal;

@Getter
@RequiredArgsConstructor
public class WebSocketUserPrincipal implements Principal {
    private final Integer userId;
    private final String email;
    private final UserRole role;

    @Override
    public String getName() {
        return String.valueOf(userId);
    }
}
