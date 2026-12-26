package com.cryptguard.vault.service;

import com.cryptguard.vault.dto.AuthResponse;
import com.cryptguard.vault.dto.LoginRequest;
import com.cryptguard.vault.dto.LogoutRequest;
import com.cryptguard.vault.dto.RefreshTokenRequest;
import com.cryptguard.vault.dto.RegisterRequest;
import com.cryptguard.vault.dto.UserProfileResponse;
import com.cryptguard.vault.entity.AccountStatus;
import com.cryptguard.vault.entity.SecurityEventType;
import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.entity.UserRole;
import com.cryptguard.vault.entity.UserSession;
import com.cryptguard.vault.exception.AccountInactiveException;
import com.cryptguard.vault.exception.DuplicateResourceException;
import com.cryptguard.vault.exception.ResourceNotFoundException;
import com.cryptguard.vault.repository.UserRepository;
import com.cryptguard.vault.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final SessionService sessionService;
    private final SecurityLogService securityLogService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            SessionService sessionService,
            SecurityLogService securityLogService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.sessionService = sessionService;
        this.securityLogService = securityLogService;
    }

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(
                request.fullName().trim(),
                normalizedEmail,
                passwordHash,
                UserRole.ROLE_USER,
                AccountStatus.ACTIVE
        );
        User saved = userRepository.save(user);
        securityLogService.recordEvent(
                saved,
                SecurityEventType.USER_REGISTERED,
                "New user account registered"
        );
        return toProfileResponse(saved);
    }


    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);

        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            securityLogService.recordEvent(
                    user,
                    SecurityEventType.LOGIN_FAILED,
                    user == null ? "Failed login attempt for unknown account" : "Failed login attempt due to invalid credentials"
            );
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            securityLogService.recordEvent(
                    user,
                    SecurityEventType.LOGIN_FAILED,
                    "Failed login attempt for inactive account status: " + user.getAccountStatus()
            );
            throw new AccountInactiveException("Account is not active");
        }

        UserSession session = sessionService.createSession(user);
        String accessToken = jwtService.generateAccessToken(user, session.getSessionIdentifier());
        String refreshToken = refreshTokenService.issueToken(user);

        securityLogService.recordEvent(
                user,
                SecurityEventType.LOGIN_SUCCESS,
                "User authenticated successfully"
        );

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                refreshToken,
                toProfileResponse(user)
        );
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshTokenService.RotatedRefreshToken rotated =
                refreshTokenService.rotateToken(request.refreshToken());
        User user = rotated.user();

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException("Account is not active");
        }

        UserSession session = sessionService.refreshSessionOrCreate(user);
        String accessToken = jwtService.generateAccessToken(user, session.getSessionIdentifier());

        securityLogService.recordEvent(
                user,
                SecurityEventType.TOKEN_REFRESHED,
                "Access token refreshed via token rotation"
        );

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                rotated.newRawRefreshToken(),
                toProfileResponse(user)
        );
    }

    @Transactional
    public void logout(Long userId, String sessionIdentifier, LogoutRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        String rawRefreshToken = request != null ? request.refreshToken() : null;
        refreshTokenService.revokeTokenForUser(rawRefreshToken, userId);
        sessionService.terminateSession(sessionIdentifier, userId);

        securityLogService.recordEvent(
                user,
                SecurityEventType.LOGOUT,
                "User logged out and session terminated"
        );
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        return toProfileResponse(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
