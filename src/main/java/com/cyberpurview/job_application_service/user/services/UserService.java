package com.cyberpurview.job_application_service.user.services;

import com.cyberpurview.job_application_service.user.entites.User;

public interface UserService {
    User getUserById(String userId);
    User getUserByEmail(String email);
    boolean userExists(String userId);
}
