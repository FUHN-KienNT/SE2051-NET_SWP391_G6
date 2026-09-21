package com.lms.util;

public record DbConfig(String url, String username, String password) {
    public static DbConfig fromEnvironment() {
        return new DbConfig(
                envOrProperty("DB_URL", "jdbc:postgresql://localhost:5432/lms"),
                envOrProperty("DB_USERNAME", "postgres"),
                envOrProperty("DB_PASSWORD", "postgres"));
    }

    private static String envOrProperty(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
