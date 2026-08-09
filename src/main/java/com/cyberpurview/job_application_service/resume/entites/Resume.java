package com.cyberpurview.job_application_service.resume.entites;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Getter
@Immutable
@Table(name = "resumes")
public class Resume {
    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    /**
     * Stored as JSON array in MySQL.
     * Example: ["Java", "Spring Boot", "MySQL"]
     */
    @Column(name = "skills", columnDefinition = "JSON")
    private String skills;

    /**
     * Stored as JSON array in MySQL.
     * Example: [{"company": "Tech A", "role": "Developer"}]
     */
    @Column(name = "experience", columnDefinition = "JSON")
    private String experience;

    /**
     * Stored as JSON array in MySQL.
     * Example: [{"school": "University", "degree": "BSc"}]
     */
    @Column(name = "education", columnDefinition = "JSON")
    private String education;

    @Column(name = "ats_score")
    private Integer atsScore;

    @Column(name = "is_active")
    private Boolean isActive;

    /**
     * Path to the generated CV PDF file on the server.
     * This path is passed to the Python script for file upload.
     * Example: C:/resumes/john_doe_cv.pdf
     */
    @Column(name = "cv_file_path")
    private String cvFilePath;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

}
