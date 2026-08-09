package com.cyberpurview.job_application_service.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class AutomationConfig {
    /**
     * Path to the directory containing Python automation scripts.
     * Configured in application.yml under automation.python.script-path
     * Example: C:/automation/scripts
     *
     * AutomationService uses this to locate and run automation.py
     */
    @Value("${automation.python.service-url:http://localhost:8000}")
    private String pythonServiceUrl;

    /**
     * Timeout in seconds for the Python automation script.
     * If the script takes longer than this - it is killed.
     * Prevents the service hanging forever if Playwright freezes.
     * Default is 120 seconds (2 minutes) if not set in yml.
     */
    @Value("${automation.python.timeout-seconds:120}")
    private int timeoutSeconds;

    /**
     * Whether to run the browser in headless mode.
     * headless=false means you can SEE the browser opening (good for demo)
     * headless=true means browser runs invisibly (good for production)
     * Default is false for POC so we can watch it work.
     */
    @Value("${automation.python.headless:false}")
    private boolean headless;
}
