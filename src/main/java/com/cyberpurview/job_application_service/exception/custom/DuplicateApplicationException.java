package com.cyberpurview.job_application_service.exception.custom;

import lombok.Getter;


/**
 * Thrown when a user tries to apply to a job they have already applied to.
 * This protects against duplicate submissions to the same job board.
 *
 * Maps to HTTP 409 Conflict response.
 */
@Getter
public class DuplicateApplicationException extends RuntimeException{
    private final String userId;
    private final String jobId;

    public DuplicateApplicationException(String userId, String jobId) {
        super(String.format(
                "User '%s' has already applied to job '%s'",
                userId, jobId
        ));
        this.userId = userId;
        this.jobId  = jobId;
    }
}
