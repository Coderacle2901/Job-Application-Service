package com.cyberpurview.job_application_service.user.repositories;

import com.cyberpurview.job_application_service.user.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,String> {
    // Find a user by their email address.
     // Useful for looking up users when email is provided instead of ID.

    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists by email.
     * Useful for validation before processing an application.
     */
    boolean existsByEmail(String email);

}
