package com.cyberpurview.job_application_service.application.utils;

import com.cyberpurview.job_application_service.application.enums.ApplicationStatus;
import lombok.Getter;

@Getter
public class AutomationResult {

    private final ApplicationStatus status;
    private final String            confirmationNumber;
    private final String            errorMessage;

    // Private constructor - use static factory methods below
    private AutomationResult(
            ApplicationStatus status,
            String confirmationNumber,
            String errorMessage) {

        this.status             = status;
        this.confirmationNumber = confirmationNumber;
        this.errorMessage       = errorMessage;
    }

    /**
     * Creates a successful result.
     * Called when Python confirms the application was submitted.
     *
     * @param confirmationNumber the confirmation returned by the job board
     */
    public static AutomationResult submitted(String confirmationNumber) {
        return new AutomationResult(
                ApplicationStatus.SUBMITTED,
                confirmationNumber,
                null
        );
    }

    /**
     * Creates a failed result.
     * Called when Python reports an error or times out.
     *
     * @param errorMessage description of what went wrong
     */
    public static AutomationResult failed(String errorMessage) {
        return new AutomationResult(
                ApplicationStatus.FAILED,
                null,
                errorMessage
        );
    }

    /**
     * Convenience method to check if automation succeeded.
     */
    public boolean isSuccessful() {
        return ApplicationStatus.SUBMITTED.equals(this.status);
    }
}
