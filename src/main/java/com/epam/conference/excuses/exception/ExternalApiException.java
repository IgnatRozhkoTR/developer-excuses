package com.epam.conference.excuses.exception;

public class ExternalApiException extends RuntimeException {

    private final String apiName;
    private final String errorDetails;

    public ExternalApiException(String apiName, String message) {
        super(String.format("External API '%s' error: %s", apiName, message));
        this.apiName = apiName;
        this.errorDetails = message;
    }

    public ExternalApiException(String apiName, String message, Throwable cause) {
        super(String.format("External API '%s' error: %s", apiName, message), cause);
        this.apiName = apiName;
        this.errorDetails = message;
    }

    public String getApiName() {
        return apiName;
    }

    public String getErrorDetails() {
        return errorDetails;
    }
}