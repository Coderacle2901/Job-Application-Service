package com.cyberpurview.job_application_service.job.services;

import com.cyberpurview.job_application_service.job.entites.Job;

import java.util.List;

public interface JobService {

    Job getJobById(String jobId);
    List<Job> getJobsByPlatform(String platform);
    Job getJobByUrl(String jobUrl);
    boolean jobExistsByUrl(String jobUrl);
}
