package ru.goodtrip.security;

import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.goodtrip.dto.AuthResponse;
import ru.goodtrip.dto.LoginRequest;
import ru.goodtrip.dto.LogoutRequest;
import ru.goodtrip.dto.RefreshRequest;
import ru.goodtrip.dto.RegisterRequest;
import ru.goodtrip.dto.UserProfileResponse;
import ru.goodtrip.entity.UserEntity;
import ru.goodtrip.entity.UserRole;
import ru.goodtrip.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthResponse register(RegisterRequest request) {
        var email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        user = userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        var email = normalizeEmail(request.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        var user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return issueTokens(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        var token = refreshTokenService.verifyActiveToken(request.refreshToken());
        var user = token.getUser();
        token.setRevokedAt(java.time.Instant.now());
        return issueTokens(user);
    }

    public void logout(LogoutRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    private AuthResponse issueTokens(UserEntity user) {
        var access = jwtService.issueAccessToken(user);
        var refresh = refreshTokenService.issueToken(user);
        return new AuthResponse(
                access.token(),
                "Bearer",
                access.expiresAt(),
                refresh.token(),
                refresh.expiresAt(),
                toProfile(user));
    }

    private UserProfileResponse toProfile(UserEntity user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
