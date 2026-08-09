package com.cyberpurview.job_application_service.exception.custom;

import lombok.Getter;



/**
 * Thrown when a requested resource does not exist in the database.
 * Examples:
 * - User not found for given userId
 * - Resume not found for given userId
 * - Job not found for given jobId
 * Maps to HTTP 404 Not Found response.
 */

@Getter
public class ResourceNotFoundException extends RuntimeException{
    private final String resourceName;
    private final String fieldName;
    private final String fieldValue;

    public ResourceNotFoundException(
            String resourceName,
            String fieldName,
            String fieldValue) {

        super(String.format(
                "%s not found with %s: '%s'",
                resourceName, fieldName, fieldValue
        ));

        this.resourceName = resourceName;
        this.fieldName    = fieldName;
        this.fieldValue   = fieldValue;
    }
}
