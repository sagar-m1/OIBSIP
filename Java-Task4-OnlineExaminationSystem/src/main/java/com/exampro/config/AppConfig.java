package com.exampro.config;

public final class AppConfig {

    public static final String APP_NAME = "ExamPro";
    public static final String APP_TAGLINE = "Online Examination & Assessment Platform";
    public static final String APP_VERSION = "1.0.0";

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 60;

    public static final int DEFAULT_EXAM_DURATION_MINUTES = 30;
    public static final int AUTO_SAVE_INTERVAL_SECONDS = 15;

    private AppConfig() {
        // Utility class
    }
}
