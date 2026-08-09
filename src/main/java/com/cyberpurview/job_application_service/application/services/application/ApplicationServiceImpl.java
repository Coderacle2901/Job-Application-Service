package com.cyberpurview.job_application_service.application.services.application;

import com.cyberpurview.job_application_service.application.dtos.ApplyRequestDto;
import com.cyberpurview.job_application_service.application.dtos.ApplyResponseDto;
import com.cyberpurview.job_application_service.application.entites.JobApplication;
import com.cyberpurview.job_application_service.application.enums.ApplicationStatus;
import com.cyberpurview.job_application_service.application.repositories.JobApplicationRepository;
import com.cyberpurview.job_application_service.application.services.automation.AutomationService;
import com.cyberpurview.job_application_service.application.utils.AutomationResult;
import com.cyberpurview.job_application_service.exception.custom.DuplicateApplicationException;
import com.cyberpurview.job_application_service.exception.custom.ResourceNotFoundException;
import com.cyberpurview.job_application_service.job.entites.Job;
import com.cyberpurview.job_application_service.job.services.JobService;
import com.cyberpurview.job_application_service.resume.entites.Resume;
import com.cyberpurview.job_application_service.resume.services.ResumeService;
import com.cyberpurview.job_application_service.user.entites.User;
import com.cyberpurview.job_application_service.user.services.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final UserService userService;
    private final ResumeService resumeService;
    private final JobService jobService;
    private final AutomationService automationService;
    private final JobApplicationRepository jobApplicationRepository;

    /**
     * Processes a job application request end to end.
     *
     * Full flow:
     * Step 1 → Fetch user by ID
     * Step 2 → Fetch active resume with CV file
     * Step 3 → Fetch job by ID
     * Step 4 → Check for duplicate application
     * Step 5 → Save application as PENDING
     * Step 6 → Call Python automation service
     * Step 7 → Update application status based on result
     * Step 8 → Return response to controller
     * @param request contains userId and jobId
     * @return ApplyResponse with status, confirmation, and details
     * @throws ResourceNotFoundException      if user, resume, or job not found
     * @throws DuplicateApplicationException  if user already applied to this job
     */
    @Transactional
    public ApplyResponseDto processApplication(ApplyRequestDto request) {

        log.info("Processing application request - userId: {} | jobId: {}",
                request.getUserId(), request.getJobId());

        // ── Step 1: Fetch User ─────────────────────────────────────────────
        log.debug("Step 1: Fetching user with id: {}", request.getUserId());
        User user = userService.getUserById(request.getUserId());
        log.debug("User found: {} ({})", user.getFullName(), user.getEmail());

        // ── Step 2: Fetch Active Resume With CV ────────────────────────────
        log.debug("Step 2: Fetching active resume for user: {}",
                user.getEmail());
        Resume resume = resumeService.getActiveResumeWithCv(
                request.getUserId()
        );
        log.debug("Resume found - ATS score: {} | CV: {}",
                resume.getAtsScore(), resume.getCvFilePath());

        // ── Step 3: Fetch Job ──────────────────────────────────────────────
        log.debug("Step 3: Fetching job with id: {}", request.getJobId());
          Job job = jobService.getJobById(request.getJobId());
        log.debug("Job found: {} at {} ({})",
                job.getTitle(), job.getCompany(), job.getPlatform());

        // ── Step 4: Duplicate Check ────────────────────────────────────────
        log.debug("Step 4: Checking for duplicate application");
        boolean alreadyApplied = jobApplicationRepository
                .existsByUserIdAndJobId(
                        request.getUserId(),
                        request.getJobId()
                );

        if (alreadyApplied) {
            log.warn("Duplicate application detected - user: {} | job: {}",
                    user.getEmail(), job.getTitle());
            throw new DuplicateApplicationException(
                    request.getUserId(),
                    request.getJobId()
            );
        }

        // ── Step 5: Save Application As PENDING ───────────────────────────
        log.debug("Step 5: Saving application as PENDING");
        JobApplication application = JobApplication.builder()
                .user(user)
                .resume(resume)
                .job(job)
                .platform(job.getPlatform())
                .status(ApplicationStatus.PENDING)
                .build();

        application = jobApplicationRepository.save(application);
        log.info("Application saved with id: {} | status: PENDING",
                application.getId());

        // ── Step 6: Call Python Automation Service ─────────────────────────
        log.info("Step 6: Triggering automation for job: {} | platform: {}",
                job.getTitle(), job.getPlatform());

        AutomationResult automationResult = automationService
                .runAutomationScript(user, resume, job);

        log.info("Automation result - status: {} | confirmation: {}",
                automationResult.getStatus(),
                automationResult.getConfirmationNumber());

        // ── Step 7: Update Application Status ─────────────────────────────
        log.debug("Step 7: Updating application status to: {}",
                automationResult.getStatus());

        application.setStatus(automationResult.getStatus());
        application.setConfirmationNumber(
                automationResult.getConfirmationNumber()
        );
        application.setErrorMessage(automationResult.getErrorMessage());

        if (automationResult.isSuccessful()) {
            application.setAppliedAt(LocalDateTime.now());
        }

        application = jobApplicationRepository.save(application);
        log.info("Application updated - id: {} | final status: {}",
                application.getId(), application.getStatus());

        // ── Step 8: Build And Return Response ─────────────────────────────
        log.debug("Step 8: Building response");
        return buildResponse(application, job, automationResult);
    }

    /**
     * Retrieves all applications for a specific user.
     * Ordered by most recent first.
     *
     * @param userId the UUID of the user
     * @return list of ApplyResponse for all applications
     */
    public java.util.List<ApplyResponseDto> getApplicationsByUser(
            String userId) {

        log.debug("Fetching all applications for user: {}", userId);

        // Validate user exists first
        userService.getUserById(userId);

        return jobApplicationRepository
                .findRecentApplicationsByUserId(userId)
                .stream()
                .map(app -> buildResponse(app, app.getJob(),
                        null))
                .toList();
    }

    /**
     * Retrieves a single application by its ID.
     *
     * @param applicationId the UUID of the application
     * @return ApplyResponse for the application
     * @throws ResourceNotFoundException if application not found
     */
    public ApplyResponseDto getApplicationById(String applicationId) {
        log.debug("Fetching application with id: {}", applicationId);

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> {
                    log.warn("Application not found with id: {}",
                            applicationId);
                    return new ResourceNotFoundException(
                            "Application", "id", applicationId
                    );
                });

        return buildResponse(application, application.getJob(), null);
    }

    /**
     * Builds the ApplyResponse from a JobApplication entity.
     * Converts the internal entity into the response the controller returns.
     *
     * @param application     the saved JobApplication entity
     * @param job             the job entity for title and company
     * @param automationResult the result from automation (can be null)
     * @return ApplyResponse DTO
     */
    private ApplyResponseDto buildResponse(
            JobApplication application,
            Job job,
            AutomationResult automationResult) {

        String message = buildMessage(application.getStatus(),
                automationResult);

        return ApplyResponseDto.builder()
                .applicationId(application.getId())
                .status(application.getStatus())
                .message(message)
                .confirmationNumber(application.getConfirmationNumber())
                .company(job.getCompany())
                .jobTitle(job.getTitle())
                .appliedAt(application.getAppliedAt())
                .build();
    }

    /**
     * Builds a human readable message based on application status.
     * This is what the frontend displays to the user.
     */
    private String buildMessage(
            ApplicationStatus status,
            AutomationResult automationResult) {

        return switch (status) {
            case SUBMITTED -> "Application submitted successfully";
            case FAILED    -> "Application failed: " +
                    (automationResult != null
                            ? automationResult.getErrorMessage()
                            : "Unknown error");
            case PENDING   -> "Application is pending";
        };
    }
}
