
package com.deutsch.auth;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/google")
    public ResponseEntity<AuthService.LoginResponse> googleLogin(
            @RequestBody @jakarta.validation.Valid GoogleLoginRequest request) {

        return ResponseEntity.ok(
                authService.loginWithGoogle(request.idToken())
        );
    }

    public record GoogleLoginRequest(
            @NotBlank(message = "Google ID token is required")
            String idToken
    ) {}
}
