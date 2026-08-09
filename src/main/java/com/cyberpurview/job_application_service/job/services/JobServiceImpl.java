package com.cyberpurview.job_application_service.job.services;

import com.cyberpurview.job_application_service.exception.custom.ResourceNotFoundException;
import com.cyberpurview.job_application_service.job.entites.Job;
import com.cyberpurview.job_application_service.job.repositories.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

        private final JobRepository jobRepository;

        /**
         * Fetches a job by its ID.
         * ApplicationService calls this to get the job URL
         * and platform before passing them to AutomationService.
         *
         * @param jobId the UUID of the job
         * @return the Job entity
         * @throws ResourceNotFoundException if no job found with given ID
         */
        public Job getJobById(String jobId) {
            log.debug("Fetching job with id: {}", jobId);

            return jobRepository.findById(jobId)
                    .orElseThrow(() -> {
                        log.warn("Job not found with id: {}", jobId);
                        return new ResourceNotFoundException(
                                "Job", "id", jobId
                        );
                    });
        }

        /**
         * Fetches all jobs for a specific platform.
         * Useful for batch processing jobs by platform.
         * Example: get all greenhouse jobs to process together.
         *
         * @param platform the platform name e.g. greenhouse, workday
         * @return list of jobs for the given platform
         */
        public List<Job> getJobsByPlatform(String platform) {
            log.debug("Fetching jobs for platform: {}", platform);

            List<Job> jobs = jobRepository.findByPlatform(platform);
            log.info("Found {} jobs for platform: {}", jobs.size(), platform);

            return jobs;
        }

        /**
         * Fetches a job by its URL.
         * Useful for checking if a job already exists before inserting.
         *
         * @param jobUrl the full URL of the job posting
         * @return the Job entity
         * @throws ResourceNotFoundException if no job found with given URL
         */
        public Job getJobByUrl(String jobUrl) {
            log.debug("Fetching job with URL: {}", jobUrl);

            return jobRepository.findByJobUrl(jobUrl)
                    .orElseThrow(() -> {
                        log.warn("Job not found with URL: {}", jobUrl);
                        return new ResourceNotFoundException(
                                "Job", "jobUrl", jobUrl
                        );
                    });
        }

        /**
         * Checks if a job exists by its URL.
         * Used to prevent duplicate job postings.
         *
         * @param jobUrl the full URL of the job posting
         * @return true if job exists, false otherwise
         */
        public boolean jobExistsByUrl(String jobUrl) {
            log.debug("Checking existence of job with URL: {}", jobUrl);
            return jobRepository.existsByJobUrl(jobUrl);
        }
    }

