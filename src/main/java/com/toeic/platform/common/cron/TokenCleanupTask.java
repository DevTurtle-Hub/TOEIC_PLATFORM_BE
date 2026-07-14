package com.toeic.platform.common.cron;

import com.toeic.platform.modules.auth.repository.InvalidatedTokenRepository;
import com.toeic.platform.modules.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupTask {

    private final RefreshTokenRepository refreshTokenRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    /**
     * Tự động chạy lúc 00:00:00 mỗi ngày (Asia/Ho_Chi_Minh).
     * Xóa toàn bộ refresh token đã hết hạn/đã bị revoke và access token blacklist đã hết hạn khỏi database.
     *
     * Cron expression: "0 0 0 * * ?"
     *   - Giây   : 0
     *   - Phút   : 0
     *   - Giờ    : 0  (nửa đêm)
     *   - Ngày   : *  (mọi ngày)
     *   - Tháng  : *  (mọi tháng)
     *   - Thứ    : ?  (không quan tâm)
     */
    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void cleanExpiredTokens() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        String timestamp = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        log.info("[TokenCleanup] ========== Bắt đầu dọn dẹp token lúc {} ==========", timestamp);

        try {
            // 1. Xóa các token đã hết hạn (expiryTime < now)
            int expiredCount = refreshTokenRepository.deleteExpiredTokens(now);
            log.info("[TokenCleanup] Đã xóa {} token hết hạn.", expiredCount);

            // 2. Xóa các token đã bị revoke (revoked = true)
            int revokedCount = refreshTokenRepository.deleteRevokedTokens();
            log.info("[TokenCleanup] Đã xóa {} token đã bị revoke.", revokedCount);

            // 3. Xóa access token blacklist đã hết hạn.
            int invalidatedCount = invalidatedTokenRepository.deleteAllExpiredTokens(now);
            log.info("[TokenCleanup] Đã xóa {} access token blacklist đã hết hạn.", invalidatedCount);

            log.info("[TokenCleanup] ========== Hoàn tất. Tổng cộng đã xóa {} token. ==========",
                    expiredCount + revokedCount + invalidatedCount);

        } catch (Exception e) {
            log.error("[TokenCleanup] Lỗi trong quá trình dọn dẹp token: {}", e.getMessage(), e);
        }
    }
}
