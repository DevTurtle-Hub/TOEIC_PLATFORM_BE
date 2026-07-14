package com.toeic.platform.modules.auth.service;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.common.security.JwtService;
import com.toeic.platform.common.utils.DateTimeUtil;
import com.toeic.platform.common.utils.StringUtil;
import com.toeic.platform.modules.auth.dto.response.AuthResponse;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OAuth2AuthenticationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse authenticate(OAuth2AuthenticationToken authentication) {
        AuthProvider provider = resolveProvider(authentication.getAuthorizedClientRegistrationId());
        OAuth2User oAuth2User = authentication.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String providerId = extractProviderId(provider, attributes);
        String email = extractEmail(attributes);
        String fullName = extractFullName(attributes);

        if (isBlank(providerId) || isBlank(email)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        User user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> findOrCreateUser(provider, providerId, email, fullName));

        if (!AccountStatus.ACTIVE.equals(user.getStatus())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        if (isBlank(user.getFullName()) && !isBlank(fullName)) {
            user.setFullName(StringUtil.normalizeName(fullName));
        }

        user.setLastLoginAt(DateTimeUtil.nowVietnam());
        User savedUser = userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        jwtService.saveRefreshTokenToDB(refreshToken, savedUser.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .role(savedUser.getRole().name())
                .tokenType("Bearer")
                .build();
    }

    private User findOrCreateUser(AuthProvider provider, String providerId, String email, String fullName) {
        return userRepository.findByEmail(email)
                .map(existingUser -> {
                    existingUser.setProvider(provider);
                    existingUser.setProviderId(providerId);
                    return existingUser;
                })
                .orElseGet(() -> User.builder()
                        .email(email)
                        .fullName(isBlank(fullName) ? email : StringUtil.normalizeName(fullName))
                        .provider(provider)
                        .providerId(providerId)
                        .role(UserRole.USER)
                        .status(AccountStatus.ACTIVE)
                        .build());
    }

    private AuthProvider resolveProvider(String registrationId) {
        if ("google".equalsIgnoreCase(registrationId)) {
            return AuthProvider.GOOGLE;
        }
        if ("facebook".equalsIgnoreCase(registrationId)) {
            return AuthProvider.FACEBOOK;
        }
        throw new AppException(ErrorCode.UNAUTHENTICATED);
    }

    private String extractProviderId(AuthProvider provider, Map<String, Object> attributes) {
        Object value = AuthProvider.GOOGLE.equals(provider)
                ? attributes.get("sub")
                : attributes.get("id");
        return value == null ? null : value.toString();
    }

    private String extractEmail(Map<String, Object> attributes) {
        Object value = attributes.get("email");
        return value == null ? null : value.toString();
    }

    private String extractFullName(Map<String, Object> attributes) {
        Object name = attributes.get("name");
        if (name != null && !isBlank(name.toString())) {
            return name.toString();
        }

        String firstName = attributes.get("first_name") == null ? "" : attributes.get("first_name").toString();
        String lastName = attributes.get("last_name") == null ? "" : attributes.get("last_name").toString();
        String fullName = (firstName + " " + lastName).trim();
        return fullName.isEmpty() ? null : fullName;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
