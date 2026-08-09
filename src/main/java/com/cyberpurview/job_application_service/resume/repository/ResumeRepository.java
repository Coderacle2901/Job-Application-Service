package com.cyberpurview.job_application_service.resume.repository;

import com.cyberpurview.job_application_service.resume.entites.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume,String> {
    /**
     * Find the active resume for a specific user.
     * A user should only have one active resume at a time.
     * This is the resume we pass to the automation script.
     */
    Optional<Resume> findByUserIdAndIsActiveTrue(String userId);

    /**
     * Find all resumes belonging to a user.
     * Useful if we need to show resume history.
     */
    List<Resume> findByUserId(String userId);

    /**
     * Check if an active resume exists for a user.
     * We validate this before attempting any application.
     * If no active resume exists we fail fast with a clear error.
     */
    boolean existsByUserIdAndIsActiveTrue(String userId);

    /**
     * Find active resume with a valid cv file path.
     * We need the CV file path for the Playwright upload step.
     * If cv_file_path is null the automation cannot upload the CV.
     */
    @Query("SELECT r FROM Resume r WHERE r.userId = :userId " +
            "AND r.isActive = true " +
            "AND r.cvFilePath IS NOT NULL")
    Optional<Resume> findActiveResumeWithCvByUserId(@Param("userId") String userId);
}
