package com.toeic.platform.modules.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Đối tượng phản hồi kết quả cấp mới Access Token về cho Client (Response DTO).
 *
 * @author YourName
 * @version 1.0
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshResponse {

    private String accessToken;

    @Builder.Default
    private String tokenType = "Bearer";
}
