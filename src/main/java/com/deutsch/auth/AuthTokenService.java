package com.deutsch.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthTokenService {

    private final byte[] secret;
    private final long expirationSeconds;

    public AuthTokenService(
            @Value("${auth.token.secret:development-only-change-me}") String secret,
            @Value("${auth.token.expiration-seconds:86400}") long expirationSeconds
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Auth token secret must be configured");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("Auth token expiration must be positive");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
    }

    public String createToken(Long userId) {
        long expiresAt = Instant.now().getEpochSecond() + expirationSeconds;
        String payload = userId + "." + expiresAt;
        String encodedPayload =
                Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(payload.getBytes(StandardCharsets.UTF_8));

        return encodedPayload + "." + sign(encodedPayload);
    }

    public Long parseToken(String token) {
        if (token == null || !token.contains(".")) {
            return null;
        }

        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return null;
        }

        String expectedSignature = sign(parts[0]);
        if (!MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.US_ASCII),
                parts[1].getBytes(StandardCharsets.US_ASCII)
        )) {
            return null;
        }

        try {
            String payload = new String(
                    Base64.getUrlDecoder().decode(parts[0]),
                    StandardCharsets.UTF_8
            );
            String[] values = payload.split("\\.");
            if (values.length != 2) {
                return null;
            }

            long expiresAt = Long.parseLong(values[1]);
            if (expiresAt < Instant.now().getEpochSecond()) {
                return null;
            }

            return Long.parseLong(values[0]);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(
                            payload.getBytes(StandardCharsets.UTF_8)
                    ));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign auth token", exception);
        }
    }
}
