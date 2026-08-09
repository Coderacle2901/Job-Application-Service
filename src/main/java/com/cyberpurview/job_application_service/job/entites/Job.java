package com.cyberpurview.job_application_service.job.entites;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "jobs")
@Getter
public class Job {
    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "location")
    private String location;

    /**
     * The actual URL of the job posting.
     * This is passed to Playwright to navigate to the job form.
     */
    @Column(name = "job_url", nullable = false)
    private String jobUrl;

    /**
     * The job board platform.
     * Example: greenhouse, workday, linkedin
     * Used to determine which automation connector to use.
     */
    @Column(name = "platform", nullable = false)
    private String platform;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
