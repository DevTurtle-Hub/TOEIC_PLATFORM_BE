package com.toeic.platform.modules.auth.repository;

import com.toeic.platform.modules.auth.entity.AuthToken;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AuthTokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {

    Optional<AuthToken> findByTokenHashAndTypeAndUsedFalse(String tokenHash, AuthTokenType type);

    @Modifying
    @Transactional
    @Query("UPDATE AuthToken t SET t.used = true WHERE t.user = :user AND t.type = :type AND t.used = false")
    int markActiveTokensAsUsed(@Param("user") User user, @Param("type") AuthTokenType type);

    @Modifying
    @Transactional
    @Query("DELETE FROM AuthToken t WHERE t.expiryTime < :now OR t.used = true")
    int deleteExpiredOrUsedTokens(@Param("now") OffsetDateTime now);
}
