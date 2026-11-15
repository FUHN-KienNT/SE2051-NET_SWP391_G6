package com.lms.util;

public record DbConfig(String url, String username, String password) {
    public static DbConfig fromEnvironment() {
        return new DbConfig(
                envOrProperty("DB_URL", "jdbc:postgresql://localhost:5432/lms_complete"),
                envOrProperty("DB_USERNAME", "postgres"),
                envOrProperty("DB_PASSWORD", "123456"));
    }

    private static String envOrProperty(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
