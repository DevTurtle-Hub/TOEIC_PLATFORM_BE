package com.toeic.platform.common.security;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.auth.repository.InvalidatedTokenRepository;
import com.toeic.platform.modules.auth.repository.RefreshTokenRepository;
import com.toeic.platform.modules.auth.entity.InvalidatedToken;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import com.toeic.platform.modules.auth.entity.RefreshToken;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Dịch vụ quản lý JSON Web Token (JWT).
 * Thực hiện tạo mới, trích xuất thông tin và kiểm tra tính hợp lệ của cặp mã Access/Refresh Token.
 *
 * @author VanQuy
 * @version 1.0
 */
@Service
public class JwtService {
    @Autowired
    private InvalidatedTokenRepository invalidatedTokenRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    // Lấy chuỗi ký tự bí mật từ file application.properties, tối thiểu phải dài 32 ký tự
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration}")
    private long accessTokenExpiry;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshTokenExpiry;

    /**
     * Rút trích Username (Email) lưu trong mã Token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Trích xuất một thuộc tính cụ thể (Claim) từ nội dung mã Token.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Tạo Access Token cơ bản dựa trên thông tin định danh của User.
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", userDetails.getAuthorities());
        return buildToken(extraClaims, userDetails.getUsername(), accessTokenExpiry);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails.getUsername(), refreshTokenExpiry);
    }

    /**
     * Logic xây dựng cấu trúc chuỗi ký số JWT theo chuẩn JJWT 0.12+.
     */
    private String buildToken(Map<String, Object> extraClaims, String subject, long expirationMs) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .id(java.util.UUID.randomUUID().toString()) // jti - JWT ID dùng cho blacklist
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSigningKey(), Jwts.SIG.HS256) // Sử dụng thuật toán mã hóa chuẩn HS256 mới
                .compact();
    }

    /**
     * Kiểm tra chuỗi Token truyền lên có khớp với tài khoản người dùng và còn hạn hay không.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Giải mã chuỗi Token để lấy toàn bộ thông tin Claims.
     * Chủ động bắt các lỗi định dạng hoặc hết hạn để ném ra Exception tường minh.
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        } catch (MalformedJwtException | UnsupportedJwtException | SignatureException | IllegalArgumentException e) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
    }

    /**
     * Tạo SecretKey an toàn từ chuỗi cấu hình bí mật.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = this.jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean isTokenBlacklisted(String tokenId) {
        return invalidatedTokenRepository.existsById(tokenId);
    }

    public void invalidateAccessToken(String token) {
        String tokenId = extractClaim(token, Claims::getId);
        Date expiration = extractExpiration(token);

        if (tokenId == null || expiration == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        invalidatedTokenRepository.save(InvalidatedToken.builder()
                .id(tokenId)
                .expiryTime(expiration.toInstant().atOffset(java.time.ZoneOffset.UTC))
                .build());
    }

    public void saveRefreshTokenToDB(String token, String email) {
        com.toeic.platform.modules.auth.entity.RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .email(email)
                .expiryTime(java.time.OffsetDateTime.now().plus(refreshTokenExpiry, java.time.temporal.ChronoUnit.MILLIS))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    /**
     * Kiểm tra xem Refresh Token gửi lên có tồn tại và còn hợp lệ trong DB không.
     */
    public boolean validateRefreshTokenInDB(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(rt -> !rt.isRevoked() && rt.getExpiryTime().isAfter(java.time.OffsetDateTime.now()))
                .orElse(false);
    }

    /**
     * Vô hiệu hóa (Revoke) Refresh Token khi người dùng bấm Đăng xuất.
     */
    public void revokeRefreshTokenInDB(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }
}
