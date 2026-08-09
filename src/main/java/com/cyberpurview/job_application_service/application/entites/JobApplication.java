package com.cyberpurview.job_application_service.application.entites;

import com.cyberpurview.job_application_service.application.enums.ApplicationStatus;
import com.cyberpurview.job_application_service.job.entites.Job;
import com.cyberpurview.job_application_service.resume.entites.Resume;
import com.cyberpurview.job_application_service.user.entites.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @Column(name = "id", length = 36, updatable = false, nullable = false)
    private String id;

    /**
     * The user who is applying.
     * Links to users table - read only reference.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * The resume used for this application.
     * Links to resumes table - read only reference.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    /**
     * The job being applied to.
     * Links to jobs table - read only reference.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    /**
     * The platform this application was submitted to.
     * Copied from job.platform for quick reference.
     */
    @Column(name = "platform")
    private String platform;

    /**
     * Current status of the application.
     * PENDING   - saved but automation not yet run
     * SUBMITTED - successfully submitted to job board
     * FAILED    - automation encountered an error
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status;

    /**
     * Confirmation number returned by the job board after submission.
     * Will be null if status is PENDING or FAILED.
     */
    @Column(name = "confirmation_number")
    private String confirmationNumber;

    /**
     * Error message if automation failed.
     * Helps with debugging - tells us exactly what went wrong.
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Timestamp when application was successfully submitted.
     * Null until automation completes successfully.
     */
    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Automatically runs before every new record is saved.
     * Handles:
     * - UUID generation to match CHAR(36) pattern in DB
     * - Default status of PENDING
     * - Created timestamp
     */
    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.status == null) {
            this.status = ApplicationStatus.PENDING;
        }
        this.createdAt = LocalDateTime.now();
    }
}
