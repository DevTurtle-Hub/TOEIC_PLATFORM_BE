package com.toeic.platform.modules.auth.service.impl;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.common.security.JwtService;
import com.toeic.platform.common.service.AuthEmailService;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.constant.AuthConstant;
import com.toeic.platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.LoginRequest;
import com.toeic.platform.modules.auth.dto.request.LogoutRequest;
import com.toeic.platform.modules.auth.dto.request.RegisterRequest;
import com.toeic.platform.modules.auth.dto.request.ResetPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.TokenRefreshRequest;
import com.toeic.platform.modules.auth.dto.request.VerifyEmailRequest;
import com.toeic.platform.modules.auth.dto.response.AuthResponse;
import com.toeic.platform.modules.auth.dto.response.AuthTokenResponse;
import com.toeic.platform.modules.auth.dto.response.TokenRefreshResponse;
import com.toeic.platform.modules.auth.dto.response.UserProfileResponse;
import com.toeic.platform.modules.auth.entity.AuthToken;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import com.toeic.platform.modules.auth.enumeration.AuthTokenType;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.auth.mapper.UserMapper;
import com.toeic.platform.modules.auth.repository.AuthTokenRepository;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.common.utils.DateTimeUtil;
import com.toeic.platform.common.utils.StringUtil;
import com.toeic.platform.modules.auth.service.AuthService;
import com.toeic.platform.modules.profile.entity.UserProfile;
import com.toeic.platform.modules.profile.repository.UserProfileRepository;
import com.toeic.platform.modules.teacher.entity.Teacher;
import com.toeic.platform.modules.teacher.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthTokenRepository authTokenRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final AuthEmailService authEmailService;
    private final TeacherRepository teacherRepository;
    private final UserProfileRepository userProfileRepository;

    @Value("${app.auth.password-reset-expiration-minutes}")
    private long passwordResetExpirationMinutes;

    @Value("${app.auth.email-verification-expiration-minutes}")
    private long emailVerificationExpirationMinutes;


    @Override
    @Transactional
    public void register(RegisterRequest request) {

        User user = userMapper.toEntity(request);
        user.setFullName(StringUtil.normalizeName(request.getFullName()));
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setStatus(AccountStatus.ACTIVE);
        user.setProvider(AuthProvider.LOCAL); // Đăng ký thường → provider mặc định là LOCAL

        User savedUser = userRepository.save(user);
        userProfileRepository.save(UserProfile.builder()
                .user(savedUser)
                .settings("{}")
                .build());
    }


    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        // Cập nhật thời gian đăng nhập gần nhất
        user.setLastLoginAt(DateTimeUtil.nowVietnam());
        userRepository.save(user);

        String accessToken =
                jwtService.generateAccessToken(userDetails);

        String refreshToken =
                jwtService.generateRefreshToken(userDetails);

        jwtService.saveRefreshTokenToDB(refreshToken, user.getEmail());

        return userMapper.toAuthResponse(user, accessToken, refreshToken);
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request, String authorizationHeader) {
        jwtService.revokeRefreshTokenInDB(request.getRefreshToken());

        if (authorizationHeader == null || !authorizationHeader.startsWith(AuthConstant.Token.BEARER_PREFIX)) {
            return;
        }

        String accessToken = authorizationHeader.substring(AuthConstant.Token.BEARER_PREFIX.length());
        try {
            jwtService.invalidateAccessToken(accessToken);
        } catch (AppException ignored) {
            // Refresh token revocation is the important logout action; stale access tokens can be ignored.
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMe() {
        User user = SecurityUtil.getCurrentUserEntity();

        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .teacherId(resolveTeacherId(user))
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .status(user.getStatus())
                .provider(user.getProvider())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    private Integer resolveTeacherId(User user) {
        if (user.getRole() != UserRole.TEACHER) {
            return null;
        }

        return teacherRepository.findByUserId(user.getUserId())
                .map(Teacher::getTeacherId)
                .orElse(null);
    }


    @Override
    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {

        String refreshToken = request.getRefreshToken();

        if (!jwtService.validateRefreshTokenInDB(refreshToken)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String email = jwtService.extractUsername(refreshToken);

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        return TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .build();
    }

    @Override
    @Transactional
    public AuthTokenResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        AuthTokenResponse response = createAuthToken(user, AuthTokenType.PASSWORD_RESET, passwordResetExpirationMinutes);
        authEmailService.sendPasswordResetEmail(user, response.getToken(), response.getExpiresAt());
        return response;
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        AuthToken authToken = getValidAuthToken(request.getToken(), AuthTokenType.PASSWORD_RESET);
        User user = authToken.getUser();

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setProvider(AuthProvider.LOCAL);
        userRepository.save(user);

        authToken.setUsed(true);
        authTokenRepository.save(authToken);
    }

    @Override
    @Transactional
    public AuthTokenResponse createEmailVerificationToken() {
        User user = SecurityUtil.getCurrentUserEntity();
        AuthTokenResponse response = createAuthToken(user, AuthTokenType.EMAIL_VERIFICATION, emailVerificationExpirationMinutes);
        authEmailService.sendEmailVerificationEmail(user, response.getToken(), response.getExpiresAt());
        return response;
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        AuthToken authToken = getValidAuthToken(request.getToken(), AuthTokenType.EMAIL_VERIFICATION);
        User user = authToken.getUser();

        user.setStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        authToken.setUsed(true);
        authTokenRepository.save(authToken);
    }

    private AuthTokenResponse createAuthToken(User user, AuthTokenType type, long expirationMinutes) {
        authTokenRepository.markActiveTokensAsUsed(user, type);

        String rawToken = UUID.randomUUID().toString() + UUID.randomUUID();
        OffsetDateTime expiresAt = DateTimeUtil.nowVietnam().plusMinutes(expirationMinutes);

        AuthToken authToken = AuthToken.builder()
                .tokenHash(hashToken(rawToken))
                .type(type)
                .user(user)
                .expiryTime(expiresAt)
                .used(false)
                .build();

        authTokenRepository.save(authToken);

        return AuthTokenResponse.builder()
                .token(rawToken)
                .expiresAt(expiresAt)
                .build();
    }

    private AuthToken getValidAuthToken(String rawToken, AuthTokenType type) {
        AuthToken authToken = authTokenRepository.findByTokenHashAndTypeAndUsedFalse(hashToken(rawToken), type)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        if (authToken.getExpiryTime().isBefore(DateTimeUtil.nowVietnam())) {
            authToken.setUsed(true);
            authTokenRepository.save(authToken);
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        return authToken;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }
}
