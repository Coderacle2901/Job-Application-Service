package com.cyberpurview.job_application_service.application.controllers;

import com.cyberpurview.job_application_service.application.dtos.ApplyRequestDto;
import com.cyberpurview.job_application_service.application.dtos.ApplyResponseDto;
import com.cyberpurview.job_application_service.application.services.application.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/apply")
    public ResponseEntity<ApplyResponseDto> applyForJob(
            @Valid @RequestBody ApplyRequestDto request) {

        log.info("Received apply request - userId: {} | jobId: {}",
                request.getUserId(), request.getJobId());

        ApplyResponseDto response = applicationService
                .processApplication(request);

        // Return 200 if submitted, 206 if failed but recorded
        if (response.getStatus().name().equals("SUBMITTED")) {
            log.info("Application successful - returning 200 OK");
            return ResponseEntity.ok(response);
        } else {
            log.warn("Application failed - returning 206 PARTIAL CONTENT");
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .body(response);
        }
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApplyResponseDto>> getApplicationsByUser(
            @PathVariable String userId) {

        log.info("Fetching applications for userId: {}", userId);

        List<ApplyResponseDto> applications = applicationService
                .getApplicationsByUser(userId);

        log.info("Returning {} applications for userId: {}",
                applications.size(), userId);

        return ResponseEntity.ok(applications);
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplyResponseDto> getApplicationById(
            @PathVariable String applicationId) {

        log.info("Fetching application with id: {}", applicationId);

        ApplyResponseDto response = applicationService
                .getApplicationById(applicationId);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("Health check called");
        return ResponseEntity.ok(
                "Job Application Service is running"
        );
    }
}