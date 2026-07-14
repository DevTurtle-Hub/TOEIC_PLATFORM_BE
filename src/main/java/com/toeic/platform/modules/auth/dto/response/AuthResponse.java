package com.toeic.platform.modules.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Đối tượng chứa thông tin phản hồi sau khi đăng nhập thành công (Response DTO).
 * Trả về bộ đôi mã Token kèm thông tin cơ bản để hiển thị lên giao diện Web.
 *
 * @author VanQuy
 * @version 1.0
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String email;
    private String fullName;
    private String role;

    @Builder.Default
    private String tokenType = "Bearer";
}
