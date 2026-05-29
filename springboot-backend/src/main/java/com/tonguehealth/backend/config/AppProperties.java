package com.tonguehealth.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String uploadDir;
    private long authTokenExpireDays;
    private String aiServiceUrl;

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public long getAuthTokenExpireDays() {
        return authTokenExpireDays;
    }

    public void setAuthTokenExpireDays(long authTokenExpireDays) {
        this.authTokenExpireDays = authTokenExpireDays;
    }

    public String getAiServiceUrl() {
        return aiServiceUrl;
    }

    public void setAiServiceUrl(String aiServiceUrl) {
        this.aiServiceUrl = aiServiceUrl;
    }
}
