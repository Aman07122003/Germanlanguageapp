
package com.deutsch.user;

import com.deutsch.auth.GoogleTokenService.GoogleUserInfo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User findOrCreateUser(GoogleUserInfo googleUser) {

        return userRepository.findByGoogleId(googleUser.googleId())
                .map(existingUser -> updateUser(existingUser, googleUser))
                .orElseGet(() -> createUser(googleUser));
    }

    private User createUser(GoogleUserInfo googleUser) {

        User user = User.builder()
                .googleId(googleUser.googleId())
                .email(googleUser.email())
                .name(googleUser.name())
                .build();

        return userRepository.save(user);
    }

    private User updateUser(User user, GoogleUserInfo googleUser) {

        user.setEmail(googleUser.email());
        user.setName(googleUser.name());

        return userRepository.save(user);
    }
}
