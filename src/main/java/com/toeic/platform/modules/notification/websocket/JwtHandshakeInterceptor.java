package com.toeic.platform.modules.notification.websocket;

import com.toeic.platform.modules.auth.constant.AuthConstant;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    public static final String AUTHORIZATION_ATTRIBUTE = "Authorization";

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        String token = UriComponentsBuilder.fromUri(request.getURI())
                .build()
                .getQueryParams()
                .toSingleValueMap()
                .get("access_token");

        if (!StringUtils.hasText(token)) {
            token = UriComponentsBuilder.fromUri(request.getURI())
                    .build()
                    .getQueryParams()
                    .toSingleValueMap()
                    .get("token");
        }

        if (StringUtils.hasText(token)) {
            String authorization = token.startsWith(AuthConstant.Token.BEARER_PREFIX)
                    ? token
                    : AuthConstant.Token.BEARER_PREFIX + token;
            attributes.put(AUTHORIZATION_ATTRIBUTE, authorization);
        }

        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception
    ) {
        // No-op.
    }
}
