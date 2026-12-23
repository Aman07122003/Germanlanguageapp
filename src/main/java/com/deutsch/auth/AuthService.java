
package com.deutsch.auth;

import com.deutsch.user.User;
import com.deutsch.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final GoogleTokenService googleTokenService;
    private final UserService userService;
    private final AuthTokenService authTokenService;

    public AuthService(
            GoogleTokenService googleTokenService,
            UserService userService,
            AuthTokenService authTokenService
    ) {
        this.googleTokenService = googleTokenService;
        this.userService = userService;
        this.authTokenService = authTokenService;
    }

    @Transactional
    public LoginResponse loginWithGoogle(String idToken) {
        GoogleTokenService.GoogleUserInfo googleUser =
                googleTokenService.verifyToken(idToken);
        User user = userService.findOrCreateUser(googleUser);

        return new LoginResponse(
                authTokenService.createToken(user.getId()),
                new AuthUser(
                        user.getId(),
                        user.getGoogleId(),
                        user.getEmail(),
                        user.getName()
                )
        );
    }

    public record LoginResponse(
            String accessToken,
            String tokenType,
            AuthUser user
    ) {
        public LoginResponse(String accessToken, AuthUser user) {
            this(accessToken, "Bearer", user);
        }
    }

    public record AuthUser(
            Long id,
            String googleId,
            String email,
            String name
    ) {
    }
}
