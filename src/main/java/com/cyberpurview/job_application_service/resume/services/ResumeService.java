package com.cyberpurview.job_application_service.resume.services;

import com.cyberpurview.job_application_service.resume.entites.Resume;

public interface ResumeService {

    Resume getActiveResumeWithCv(String userId);
    Resume getActiveResume(String userId);
    boolean hasActiveResumeWithCV(String userId);
}
