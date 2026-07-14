package com.toeic.platform.modules.auth.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Thực thể quản lý thông tin tài khoản người dùng (Học viên, Giáo viên, Admin) trong hệ thống.
 * Kế thừa các trường kiểm toán (Audit Logs) từ {@link BaseEntity}.
 *
 * @author YourName
 * @version 1.0
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    /**
     * Định danh duy nhất của mỗi tài khoản trong hệ thống (Auto Increment).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * Tài khoản đăng nhập (Email), bắt buộc và duy nhất.
     */
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    /**
     * Mật khẩu đã mã hóa bằng BCrypt. Cho phép null nếu đăng nhập bằng Google/Facebook.
     */
    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    /**
     * Số điện thoại liên lạc hoặc dùng để nhận OTP xác thực, duy nhất.
     */
    @Column(name = "phone_number", unique = true, length = 20)
    private String phoneNumber;

    /**
     * Nguồn gốc tạo tài khoản.
     * Ánh xạ trực tiếp sang Enum AuthProvider của Postgres.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private AuthProvider provider;

    /**
     * ID định danh duy nhất do Google hoặc Facebook cấp cho tài khoản mạng xã hội đó.
     */
    @Column(name = "provider_id", length = 255)
    private String providerId;

    /**
     * Vai trò/Phân quyền của người dùng trong hệ thống (USER, TEACHER, ADMIN).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    /**
     * Trạng thái hiện tại của tài khoản (ACTIVE, PENDING, SUSPENDED, BANNED).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AccountStatus status;

    /**
     * Thời điểm cuối cùng người dùng thực hiện đăng nhập vào hệ thống.
     */
    @Column(name = "last_login_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime lastLoginAt;

    /**
     * Mốc thời gian kết thúc hình phạt khóa tạm thời (chỉ áp dụng khi status = SUSPENDED).
     */
    @Column(name = "suspended_until", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime suspendedUntil;
}