package com.cyberpurview.job_application_service.application.services.application;

import com.cyberpurview.job_application_service.application.dtos.ApplyRequestDto;
import com.cyberpurview.job_application_service.application.dtos.ApplyResponseDto;

import java.util.List;

public interface ApplicationService {
    ApplyResponseDto processApplication(ApplyRequestDto applyRequestDto);
    List<ApplyResponseDto> getApplicationsByUser(String userId);
    ApplyResponseDto getApplicationById(String applicationId);
}
