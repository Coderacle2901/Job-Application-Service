package com.cyberpurview.job_application_service.application.dtos;

import com.cyberpurview.job_application_service.application.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
@Builder
@Getter
public class ApplyResponseDto {
    /**
     * The generated ID of the application record.
     * Can be used to query application status later.
     */
    private String applicationId;

    /**
     * The current status of the application.
     * PENDING   - should not be returned to client
     * SUBMITTED - application went through successfully
     * FAILED    - something went wrong during automation
     */
    private ApplicationStatus status;

    /**
     * Example: "Application submitted successfully"
     * Example: "Application failed - could not locate submit button"
     */
    private String message;

    /**
     * Confirmation number returned by the job board.
     * Will be null if status is FAILED.
     */
    private String confirmationNumber;

    /**
     * Name of the company applied to.
     * Useful for frontend display without extra API calls.
     */
    private String company;

    /**
     * Title of the job applied to.
     * Useful for frontend display without extra API calls.
     */
    private String jobTitle;

    /**
     * Timestamp of when the application was processed.
     */
    private LocalDateTime appliedAt;
}
