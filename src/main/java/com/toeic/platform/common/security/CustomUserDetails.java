package com.toeic.platform.common.security;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Lớp bọc bảo mật (Adapter) chuyển đổi thực thể {@link User} của hệ thống
 * thành đối tượng {@link UserDetails} mà Spring Security có thể nhận diện dữ liệu.
 *
 * @author YourName
 * @version 1.0
 */
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    // Chứa thực thể User gốc của bạn bên trong
    private final User user;

    /**
     * Cung cấp hàm getter nhanh để lấy ngược lại thực thể User gốc của bạn
     * khi cần dùng ở các tầng Service khác.
     */
    public User getUser() {
        return this.user;
    }

    /**
     * Lấy ra ID của người dùng mà không cần bóc vỏ Entity.
     */
    public Integer getUserId() {
        return user.getUserId();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Biến đổi UserRole (USER, TEACHER, ADMIN) thành SimpleGrantedAuthority kèm tiền tố ROLE_
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // Dùng email làm tên đăng nhập định danh
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Bạn có thể tùy biến thêm logic nếu cần
    }

    @Override
    public boolean isAccountNonLocked() {
        // Tài khoản không bị khóa khi trạng thái không phải là SUSPENDED hoặc BANNED
        return !AccountStatus.SUSPENDED.equals(user.getStatus())
                && !AccountStatus.BANNED.equals(user.getStatus());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Tạm thời chưa khóa đăng nhập theo trạng thái PENDING; chỉ chặn tài khoản bị khóa hoặc cấm.
        return !AccountStatus.SUSPENDED.equals(user.getStatus())
                && !AccountStatus.BANNED.equals(user.getStatus());
    }
}
