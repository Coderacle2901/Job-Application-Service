package com.cyberpurview.job_application_service.user.services;

import com.cyberpurview.job_application_service.exception.custom.ResourceNotFoundException;
import com.cyberpurview.job_application_service.user.entites.User;
import com.cyberpurview.job_application_service.user.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    /**
     * Fetches a user by their ID.
     * Throws ResourceNotFoundException if user does not exist.
     * ApplicationService calls this first before doing anything else.
     *
     * @param userId the UUID of the user
     * @return the User entity
     * @throws ResourceNotFoundException if no user found with given ID
     */
    public User getUserById(String userId) {
        log.debug("Fetching user with id: {}", userId);

        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with id: {}", userId);
                    return new ResourceNotFoundException(
                            "User", "id", userId
                    );
                });
    }

    /**
     * Fetches a user by their email address.
     * Useful when email is provided instead of ID.
     *
     * @param email the email address of the user
     * @return the User entity
     * @throws ResourceNotFoundException if no user found with given email
     */
    public User getUserByEmail(String email) {
        log.debug("Fetching user with email: {}", email);

        return userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found with email: {}", email);
                    return new ResourceNotFoundException(
                            "User", "email", email
                    );
                });
    }

    /**
     * Checks if a user exists by their ID.
     * Lightweight check - does not fetch the full entity.
     * Used for quick validation before processing.
     *
     * @param userId the UUID of the user
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String userId) {
        log.debug("Checking existence of user with id: {}", userId);
        return userRepository.existsById(userId);
    }
}
