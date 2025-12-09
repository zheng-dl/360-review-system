package com.review360.exception;

public final class ErrorCode {

    // Authentication errors
    public static final String AUTH_INVALID_CREDENTIALS = "AUTH_001";
    public static final String AUTH_INVALID_TOKEN = "AUTH_002";
    public static final String AUTH_ACCOUNT_LOCKED = "AUTH_003";
    public static final String AUTH_UNAUTHORIZED = "AUTH_004";

    // Validation errors
    public static final String VALIDATION_REQUIRED_FIELD = "VALIDATION_001";
    public static final String VALIDATION_INVALID_FORMAT = "VALIDATION_002";
    public static final String VALIDATION_SCORE_OUT_OF_RANGE = "VALIDATION_003";
    public static final String VALIDATION_MIN_MAX_SCORE = "VALIDATION_004";

    // Business logic errors
    public static final String BUSINESS_DUPLICATE_RELATIONSHIP = "BUSINESS_001";
    public static final String BUSINESS_MISSING_SELF_REVIEW = "BUSINESS_002";
    public static final String BUSINESS_TOKEN_ALREADY_USED = "BUSINESS_003";
    public static final String BUSINESS_CYCLE_NOT_ACTIVE = "BUSINESS_004";
    public static final String BUSINESS_CYCLE_CLOSED = "BUSINESS_005";
    public static final String BUSINESS_EMAIL_ALREADY_SENT = "BUSINESS_006";
    public static final String BUSINESS_CANNOT_CHANGE_QUESTIONNAIRE_AFTER_SEND = "BUSINESS_007";

    // Resource errors
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_001";
    public static final String RESOURCE_DELETED = "RESOURCE_002";
    public static final String RESOURCE_INVALID_REFERENCE = "RESOURCE_003";
    public static final String USER_NOT_FOUND = "RESOURCE_004";

    // System errors
    public static final String SYSTEM_DATABASE_ERROR = "SYSTEM_001";
    public static final String SYSTEM_EMAIL_ERROR = "SYSTEM_002";
    public static final String SYSTEM_CONCURRENCY_ERROR = "SYSTEM_003";

    private ErrorCode() {
        // Utility class, prevent instantiation
    }
}
