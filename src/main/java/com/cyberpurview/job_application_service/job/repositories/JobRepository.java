package com.cyberpurview.job_application_service.job.repositories;

import com.cyberpurview.job_application_service.job.entites.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job,String> {
    /**
     * Find all jobs for a specific platform.
     * Example: findByPlatform("greenhouse")
     * Useful when we want to batch process jobs by platform.
     */
    List<Job> findByPlatform(String platform);

    /**
     * Find a job by its URL.
     * Prevents duplicate job entries in the database.
     */
    Optional<Job> findByJobUrl(String jobUrl);

    /**
     * Find all jobs by company name.
     * Useful for filtering jobs by company.
     */
    List<Job> findByCompanyIgnoreCase(String company);

    /**
     * Check if a job exists by URL.
     * Used to prevent duplicate job postings.
     */
    boolean existsByJobUrl(String jobUrl);
}
