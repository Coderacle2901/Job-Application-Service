package com.cyberpurview.job_application_service.application.enums;

 // PENDING   - application record created, automation not yet run
 // SUBMITTED - automation ran successfully, application submitted
 // FAILED    - automation ran but something went wrong
public enum ApplicationStatus {
    PENDING,SUBMITTED,FAILED
}
