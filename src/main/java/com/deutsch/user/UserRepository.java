
package com.deutsch.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user using Google's unique account ID
    Optional<User> findByGoogleId(String googleId);

    // Find user using email
    Optional<User> findByEmail(String email);

    // Check whether a Google account already exists
    boolean existsByGoogleId(String googleId);

    // Check whether an email already exists
    boolean existsByEmail(String email);
}
