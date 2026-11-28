
package com.deutsch.auth;

import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public String loginWithGoogle(String idToken) {

        return "Authentication service is working";
    }
}
