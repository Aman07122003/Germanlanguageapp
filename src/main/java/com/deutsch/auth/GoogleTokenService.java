
package com.deutsch.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Service
public class GoogleTokenService {

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenService(
            @Value("${google.oauth.client-id}") String clientId) {

        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(clientId))
                .build();
    }

    public GoogleUserInfo verifyToken(String idToken) {

        if (idToken == null || idToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Google ID token cannot be empty"
            );
        }

        try {

            GoogleIdToken googleIdToken = verifier.verify(idToken);

            if (googleIdToken == null) {
                throw new IllegalArgumentException(
                        "Invalid Google ID token"
                );
            }

            GoogleIdToken.Payload payload =
                    googleIdToken.getPayload();

            String googleId = payload.getSubject();
            String email = payload.getEmail();

            boolean emailVerified =
                    Boolean.TRUE.equals(payload.getEmailVerified());

            if (googleId == null || email == null || !emailVerified) {
                throw new IllegalArgumentException(
                        "Google account information is invalid"
                );
            }

            String name = (String) payload.get("name");
            String picture = (String) payload.get("picture");

            return new GoogleUserInfo(
                    googleId,
                    email,
                    name,
                    picture
            );

        } catch (GeneralSecurityException | IOException e) {

            throw new IllegalArgumentException(
                    "Unable to verify Google ID token", e
            );
        }
    }

    public record GoogleUserInfo(
            String googleId,
            String email,
            String name,
            String picture
    ) {}
}
