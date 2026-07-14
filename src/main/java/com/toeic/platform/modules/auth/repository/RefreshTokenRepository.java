package com.toeic.platform.modules.auth.repository;

import com.toeic.platform.modules.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    // Dùng cho scheduled cleanup — trả về số lượng token đã xóa để log
    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.expiryTime < :now")
    int deleteExpiredTokens(@Param("now") OffsetDateTime now);

    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.revoked = true")
    int deleteRevokedTokens();

}
