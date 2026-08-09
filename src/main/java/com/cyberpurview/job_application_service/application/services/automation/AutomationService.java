package com.cyberpurview.job_application_service.application.services.automation;

import com.cyberpurview.job_application_service.application.utils.AutomationResult;
import com.cyberpurview.job_application_service.config.AutomationConfig;
import com.cyberpurview.job_application_service.job.entites.Job;
import com.cyberpurview.job_application_service.resume.entites.Resume;
import com.cyberpurview.job_application_service.user.entites.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutomationService {

    private final RestTemplate restTemplate;
    private final AutomationConfig automationConfig;

    /**
     * Calls the Python automation service to submit a job application.
     *
     * Sends a POST request to Python FastAPI with all required data.
     * Python handles the browser automation and returns the result.
     *
     * @param user   the user who is applying
     * @param resume the user's active resume with CV path
     * @param job    the job being applied to
     * @return AutomationResult with status and confirmation
     */
    public AutomationResult runAutomationScript(
            User user,
            Resume resume,
            Job job) {

        log.info("Calling Python automation service for user: {} | job: {}",
                user.getEmail(), job.getTitle());

        try {
            // Build the request payload
            Map<String, String> request = buildRequest(user, resume, job);
            log.debug("Automation request payload: {}", request);

            // Call Python service
            String pythonServiceUrl = automationConfig.getPythonServiceUrl()
                    + "/submit-application";

            log.debug("Calling Python service at: {}", pythonServiceUrl);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    pythonServiceUrl,
                    request,
                    Map.class
            );

            log.debug("Python service response: {}", response.getBody());

            // Parse response
            return parseResponse(response);

        } catch (RestClientException ex) {
            log.error("Failed to reach Python automation service: {}",
                    ex.getMessage());
            return AutomationResult.failed(
                    "Could not reach automation service: " + ex.getMessage()
            );

        } catch (Exception ex) {
            log.error("Unexpected error calling automation service: {}",
                    ex.getMessage(), ex);
            return AutomationResult.failed(
                    "Unexpected error: " + ex.getMessage()
            );
        }
    }

    /**
     * Builds the request payload to send to Python.
     * Clean named fields - much better than argument lists.
     */
    private Map<String, String> buildRequest(
            User user,
            Resume resume,
            Job job) {

        Map<String, String> request = new HashMap<>();
        request.put("jobUrl",      job.getJobUrl());
        request.put("platform",    job.getPlatform());
        request.put("firstName",   extractFirstName(user.getFullName()));
        request.put("lastName",    extractLastName(user.getFullName()));
        request.put("email",       user.getEmail());
        request.put("phone",       user.getPhone() != null
                ? user.getPhone() : "");

        request.put("address",user.getLocation());
        request.put("cvFilePath",  resume.getCvFilePath());
        request.put("headless",    String.valueOf(
                automationConfig.isHeadless()));
        return request;
    }

    /**
     * Parses the HTTP response from Python service.
     * Python returns: {"status": "SUBMITTED", "confirmation": "GH-123"}
     * or:             {"status": "FAILED", "error": "reason here"}
     */
    private AutomationResult parseResponse(ResponseEntity<Map> response) {
        if (response.getBody() == null) {
            log.error("Python service returned empty response body");
            return AutomationResult.failed("Empty response from automation service");
        }

        Map body = response.getBody();
        String status       = (String) body.get("status");
        String confirmation = (String) body.get("confirmation");
        String error        = (String) body.get("error");

        if ("SUBMITTED".equalsIgnoreCase(status)) {
            log.info("Application submitted. Confirmation: {}", confirmation);
            return AutomationResult.submitted(confirmation);
        } else {
            log.warn("Application failed. Reason: {}", error);
            return AutomationResult.failed(error);
        }
    }

    private String extractFirstName(String fullName) {
        if (fullName == null || fullName.isBlank()) return "";
        return fullName.split(" ")[0];
    }

    private String extractLastName(String fullName) {
        if (fullName == null || fullName.isBlank()) return "";
        String[] parts = fullName.split(" ");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }
}
