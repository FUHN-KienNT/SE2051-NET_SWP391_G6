package com.lms.service;

import com.lms.dao.EmailVerificationDAO;
import com.lms.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Coordinates pending registrations, email-code confirmation and code retries. */
public class EmailVerificationService {

    private static final Logger LOGGER = Logger.getLogger(EmailVerificationService.class.getName());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long CODE_EXPIRY_MINUTES = 10;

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
        String code = generateCode();
        verificationDAO.createPendingUser(user, hashVerificationCode(code),
                Instant.now().plus(CODE_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        boolean emailSent = sendVerificationEmail(user.getEmail(), code);
        return new RegistrationOutcome(true, emailSent);
    }

    public boolean verify(String email, String code) throws java.sql.SQLException {
        if (email == null || email.isBlank() || code == null || !code.matches("\\d{6}")) {
            return false;
        }
        return verificationDAO.activateUserForCode(email.trim(), hashVerificationCode(code));
    }

    public int getResendCooldownSeconds(String email) throws java.sql.SQLException {
        return verificationDAO.getResendCooldownSeconds(email);
    }

    /** Always safe to call from a public endpoint; the caller should return a generic message. */
    public boolean resend(String currentEmail, String newEmail) throws java.sql.SQLException {
        if (newEmail == null || newEmail.isBlank()) {
            return false;
        }

        String accountEmail = currentEmail == null || currentEmail.isBlank()
                ? newEmail.trim() : currentEmail.trim();
        String code = generateCode();
        boolean issued = verificationDAO.updatePendingEmailAndIssueCode(
                accountEmail, newEmail.trim(), hashVerificationCode(code),
                Instant.now().plus(CODE_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        if (issued) {
            sendVerificationEmail(newEmail.trim(), code);
        }
        return issued;
    }

    private boolean sendVerificationEmail(String email, String code) {
        try {
            emailSender.sendVerificationCode(email, code);
            return true;
        } catch (Exception exception) {
            // Never put the verification code or SMTP credentials in application logs.
            LOGGER.log(Level.WARNING, "Could not deliver an LMS verification email.", exception);
            return false;
        }
    }

    private static String generateCode() {
        return String.format(Locale.ROOT, "%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private static String hashVerificationCode(String code) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    public record RegistrationOutcome(boolean accountCreated, boolean emailSent) {
    }
}
