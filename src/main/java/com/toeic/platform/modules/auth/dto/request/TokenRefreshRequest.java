package com.toeic.platform.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Đối tượng hứng dữ liệu yêu cầu gia hạn mã Token từ phía Client (Request DTO).
 *
 * @author YourName
 * @version 1.0
 */
@Getter
@Setter
public class TokenRefreshRequest {

    @NotBlank(message = "Refresh Token không được để trống")
    private String refreshToken;
}
