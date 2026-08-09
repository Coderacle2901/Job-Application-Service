package com.cyberpurview.job_application_service.application.repositories;

import com.cyberpurview.job_application_service.application.entites.JobApplication;
import com.cyberpurview.job_application_service.application.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication,String> {
    /**
     * Find all applications submitted by a specific user.
     * Powers the user's application history dashboard.
     */
    List<JobApplication> findByUserId(String userId);

    /**
     * Find all applications with a specific status.
     * Example: findByStatus(ApplicationStatus.FAILED)
     * Useful for retry logic and monitoring.
     */
    List<JobApplication> findByStatus(ApplicationStatus status);

    /**
     * Find all applications for a specific user with a specific status.
     * Example: get all SUBMITTED applications for a user.
     */
    List<JobApplication> findByUserIdAndStatus(
            String userId,
            ApplicationStatus status
    );

    /**
     * CRITICAL - Duplicate application check.
     * Before applying we always check if this user has already
     * applied to this job. Prevents duplicate submissions.
     */
    boolean existsByUserIdAndJobId(String userId, String jobId);

    /**
     * Find a specific application by user and job.
     * Useful for checking the status of a specific application.
     */
    Optional<JobApplication> findByUserIdAndJobId(
            String userId,
            String jobId
    );

    /**
     * Count total applications per user.
     * Useful for analytics and usage tracking.
     */
    long countByUserId(String userId);

    /**
     * Count applications by status for a user.
     * Example: how many SUBMITTED vs FAILED for this user.
     */
    long countByUserIdAndStatus(String userId, ApplicationStatus status);

    /**
     * Find all applications for a specific job posting.
     * Useful to see how many users applied to the same job.
     */
    List<JobApplication> findByJobId(String jobId);

    /**
     * Find the most recent applications for a user.
     * Orders by creation date descending.
     */
    @Query("SELECT ja FROM JobApplication ja " +
            "WHERE ja.user.id = :userId " +
            "ORDER BY ja.createdAt DESC")
    List<JobApplication> findRecentApplicationsByUserId(
            @Param("userId") String userId
    );
}
