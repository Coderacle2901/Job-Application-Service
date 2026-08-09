package com.cyberpurview.job_application_service.resume.services;

import com.cyberpurview.job_application_service.exception.custom.ResourceNotFoundException;
import com.cyberpurview.job_application_service.resume.entites.Resume;
import com.cyberpurview.job_application_service.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {


    private final ResumeRepository resumeRepository;

    /**
     * Fetches the active resume for a user that has a valid CV file path.
     * This is the PRIMARY method ApplicationService calls.
     *
     * Why we need cvFilePath:
     * The Python automation script uploads the CV PDF to the job form.
     * Without a valid CV file path the automation cannot complete.
     *
     * @param userId the UUID of the user
     * @return the active Resume entity with a valid cv file path
     * @throws ResourceNotFoundException if no active resume with CV found
     */
    public Resume getActiveResumeWithCv(String userId) {
        log.debug("Fetching active resume with CV for user: {}", userId);

        return resumeRepository.findActiveResumeWithCvByUserId(userId)
                .orElseThrow(() -> {
                    log.warn(
                            "No active resume with CV file found for user: {}",
                            userId
                    );
                    return new ResourceNotFoundException(
                            "Resume",
                            "userId",
                            userId + " (active resume with CV file required)"
                    );
                });
    }

    /**
     * Fetches the active resume for a user.
     * Use this when CV file path is not strictly required.
     *
     * @param userId the UUID of the user
     * @return the active Resume entity
     * @throws ResourceNotFoundException if no active resume found
     */
    public Resume getActiveResume(String userId){
        log.debug("Fetching active resume for user: {}", userId);

        return resumeRepository.findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> {
                    log.warn("No active resume found for user: {}", userId);
                    return new ResourceNotFoundException(
                            "Resume", "userId", userId
                    );
                });
    }


    public boolean hasActiveResumeWithCV(String userId) {
        log.debug("Checking active resume with CV for user: {}", userId);
        return resumeRepository.findActiveResumeWithCvByUserId(userId)
                .isPresent();
    }
}
