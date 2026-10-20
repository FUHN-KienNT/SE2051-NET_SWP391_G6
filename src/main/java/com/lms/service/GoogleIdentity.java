package com.lms.service;

public record GoogleIdentity(String subject, String email, String fullName,
        boolean emailVerified) {
}
