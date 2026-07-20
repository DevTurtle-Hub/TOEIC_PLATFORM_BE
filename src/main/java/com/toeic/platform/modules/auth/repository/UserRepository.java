package com.toeic.platform.modules.auth.repository;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Tầng giao tiếp dữ liệu (Repository) cho thực thể {@link User}.
 * Chịu trách nhiệm thực hiện các câu lệnh truy vấn SQL xuống bảng 'users' trong Postgres.
 *
 * @author YourName
 * @version 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
    
    Optional<User> findByProviderId(String providerId);

    Optional<User> findByProviderAndProviderId(AuthProvider provider, String providerId);

    /**
     * Cập nhật trạng thái và mốc thời gian khóa tạm thời của người dùng.
     * Sử dụng câu lệnh JPQL chỉnh sửa trực tiếp dữ liệu (Cần có {@link Modifying}).
     *
     * @param userId   ID của tài khoản cần xử lý.
     * @param status   Trạng thái mới cần cập nhật (ví dụ: SUSPENDED).
     * @param lockTime Thời mốc mở khóa (ví dụ: Hiện tại + 30 phút).
     * @return Số lượng bản ghi bị ảnh hưởng dưới database.
     */
    @Modifying
    @Query("UPDATE User u SET u.status = :status, u.suspendedUntil = :lockTime WHERE u.userId = :userId")
    int suspendUser(@Param("userId") Integer userId,
                    @Param("status") AccountStatus status,
                    @Param("lockTime") OffsetDateTime lockTime);

    /**
     * Tự động mở khóa cho các tài khoản đã hết hạn hình phạt SUSPENDED.
     * Hàm này rất hữu ích khi kết hợp với Spring Scheduler (Hẹn giờ quét hệ thống mỗi phút).
     *
     * @param now Thời gian hiện tại của hệ thống.
     * @return Số lượng tài khoản được mở khóa thành công về trạng thái ACTIVE.
     */
    @Modifying
    @Query("UPDATE User u SET u.status = 'ACTIVE', u.suspendedUntil = null " +
            "WHERE u.status = 'SUSPENDED' AND u.suspendedUntil <= :now")
    int autoUnlockExpiredUsers(@Param("now") OffsetDateTime now);
}
