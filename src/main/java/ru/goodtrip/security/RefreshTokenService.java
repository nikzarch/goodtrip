package ru.goodtrip.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.goodtrip.config.JwtProperties;
import ru.goodtrip.entity.RefreshTokenEntity;
import ru.goodtrip.entity.UserEntity;
import ru.goodtrip.repository.RefreshTokenRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    public RefreshTokenValue issueToken(UserEntity user) {
        String rawToken = generateRawToken();
        String tokenHash = sha256(rawToken);
        Instant expiresAt = Instant.now().plus(jwtProperties.refreshTtl());

        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setUser(user);
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(expiresAt);
        refreshTokenRepository.save(entity);

        return new RefreshTokenValue(rawToken, expiresAt);
    }

    @Transactional(readOnly = true)
    public RefreshTokenEntity verifyActiveToken(String rawToken) {
        var entity = refreshTokenRepository.findByTokenHash(sha256(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (!entity.isActive(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }
        return entity;
    }

    public void revoke(String rawToken) {
        var entity = verifyActiveToken(rawToken);
        entity.setRevokedAt(Instant.now());
        refreshTokenRepository.save(entity);
    }

    private String generateRawToken() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash refresh token", ex);
        }
    }

    public record RefreshTokenValue(String token, Instant expiresAt) {
    }
}
