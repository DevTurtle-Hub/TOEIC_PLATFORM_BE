package com.toeic.platform.modules.auth.repository;

import com.toeic.platform.modules.auth.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

/**
 * Kho lưu trữ quản lý danh sách Token bị vô hiệu hóa (JWT Blacklist Repository).
 * Thực hiện kiểm tra tính hợp lệ và dọn dẹp các token đã hết hạn để tối ưu dung lượng DB.
 *
 * @author YourName
 * @version 1.0
 */
@Repository
public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {

    /**
     * TỰ ĐỘNG DỌN DẸP: Xóa bỏ tất cả các token đã quá hạn khỏi Database.
     * Hàm này sẽ được gọi bởi một cron job tự động (Spring Scheduler) để giải phóng dung lượng.
     *
     * @param now Mốc thời gian hiện tại (OffsetDateTime).
     * @return Số lượng bản ghi đã được xóa.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM InvalidatedToken t WHERE t.expiryTime < :now")
    int deleteAllExpiredTokens(@Param("now") OffsetDateTime now);
}
