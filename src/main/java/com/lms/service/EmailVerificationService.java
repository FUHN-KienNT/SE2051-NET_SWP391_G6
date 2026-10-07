package com.lms.service;

import com.lms.dao.EmailVerificationDAO;
import com.lms.model.User;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Coordinates pending registrations, token confirmation and verification-email retries. */
public class EmailVerificationService {

    private static final Logger LOGGER = Logger.getLogger(EmailVerificationService.class.getName());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long TOKEN_EXPIRY_HOURS = 24;

    private final EmailVerificationDAO verificationDAO;
    private final SmtpEmailSender emailSender;

    public EmailVerificationService() {
        this(new EmailVerificationDAO(), new SmtpEmailSender());
    }

    EmailVerificationService(EmailVerificationDAO verificationDAO, SmtpEmailSender emailSender) {
        this.verificationDAO = verificationDAO;
        this.emailSender = emailSender;
    }

    public RegistrationOutcome registerPendingUser(User user) throws java.sql.SQLException {
        String token = generateToken();
        verificationDAO.createPendingUser(user, hashToken(token),
                Instant.now().plus(TOKEN_EXPIRY_HOURS, ChronoUnit.HOURS));
        boolean emailSent = sendVerificationEmail(user.getEmail(), token);
        return new RegistrationOutcome(true, emailSent);
    }

    public boolean verify(String rawToken) throws java.sql.SQLException {
        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }
        return verificationDAO.activateUserForToken(hashToken(rawToken));
    }

    /** Always safe to call from a public endpoint; the caller should return a generic message. */
    public void resend(String email) throws java.sql.SQLException {
        if (email == null || email.isBlank()) {
            return;
        }

        String token = generateToken();
        boolean issued = verificationDAO.issueTokenForPendingEmail(
                email, hashToken(token), Instant.now().plus(TOKEN_EXPIRY_HOURS, ChronoUnit.HOURS));
        if (issued) {
            sendVerificationEmail(email.trim(), token);
        }
    }

    private boolean sendVerificationEmail(String email, String token) {
        try {
            emailSender.sendVerificationEmail(email, buildVerificationUrl(token));
            return true;
        } catch (Exception exception) {
            // Never put the raw token or SMTP credentials in application logs.
            LOGGER.log(Level.WARNING, "Could not deliver an LMS verification email.", exception);
            return false;
        }
    }

    private String buildVerificationUrl(String token) {
        String baseUrl = setting("APP_BASE_URL", "http://localhost:8081/lms");
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/auth/verify-email?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    private static String setting(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public record RegistrationOutcome(boolean accountCreated, boolean emailSent) {
    }
}
