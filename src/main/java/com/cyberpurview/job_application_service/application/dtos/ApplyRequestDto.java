package com.cyberpurview.job_application_service.application.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ApplyRequestDto {
    /**
     * The ID of the user who wants to apply.
     * Must match an existing record in the users table.
     */
    @NotBlank(message = "userId is required")
    private String userId;

    /**
     * The ID of the job to apply to.
     * Must match an existing record in the jobs table.
     */
    @NotBlank(message = "jobId is required")
    private String jobId;
}
