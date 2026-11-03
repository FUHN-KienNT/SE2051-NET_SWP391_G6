package com.lms.service;

import com.lms.dao.PasswordResetDAO;
import com.lms.dao.UserDAO;
import com.lms.model.User;
import com.lms.util.PasswordHasher;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Password change and email-based password reset workflows. */
public class PasswordResetService {

    private static final Logger LOGGER = Logger.getLogger(PasswordResetService.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long CODE_EXPIRY_MINUTES = 10;

    private final PasswordResetDAO resetDAO;
    private final UserDAO userDAO;
    private final SmtpEmailSender emailSender;

    public PasswordResetService() {
        this(new PasswordResetDAO(), new UserDAO(), new SmtpEmailSender());
    }

    PasswordResetService(PasswordResetDAO resetDAO, UserDAO userDAO, SmtpEmailSender emailSender) {
        this.resetDAO = resetDAO;
        this.userDAO = userDAO;
        this.emailSender = emailSender;
    }

    /** Sends a short-lived code to active or inactive, unlocked accounts. */
    public RequestResult requestReset(String email) throws SQLException {
        if (!isValidEmail(email)) {
            return RequestResult.INVALID_EMAIL;
        }

        String code = generateCode();
        PasswordResetDAO.IssueCodeResult issue = resetDAO.issueCode(
                email.trim(), code, Instant.now().plus(CODE_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        if (issue.status() == PasswordResetDAO.IssueCodeStatus.EMAIL_NOT_FOUND) {
            return RequestResult.EMAIL_NOT_FOUND;
        }
        if (issue.status() == PasswordResetDAO.IssueCodeStatus.RATE_LIMITED) {
            return RequestResult.RATE_LIMITED;
        }
        if (issue.status() != PasswordResetDAO.IssueCodeStatus.ISSUED || issue.account() == null) {
            return RequestResult.INVALID_EMAIL;
        }

        PasswordResetDAO.ResetAccount account = issue.account();
        try {
            emailSender.sendPasswordResetCode(account.email(), account.fullName(), code);
            return RequestResult.CODE_SENT;
        } catch (Exception exception) {
            // Do not log reset codes, addresses, or SMTP credentials.
            LOGGER.log(Level.WARNING, "Could not deliver a password reset email ({0}).", exception.getClass().getSimpleName());
            resetDAO.invalidateCode(account.userId(), code);
            return RequestResult.EMAIL_DELIVERY_FAILED;
        }
    }

    public boolean resetPassword(String email, String code, String newPassword) throws SQLException {
        if (!isValidEmail(email) || code == null || !code.matches("\\d{6}")
                || !isValidNewPassword(newPassword)) {
            return false;
        }
        return resetDAO.consumeCodeAndUpdatePassword(
                email.trim(), code, PasswordHasher.hash(newPassword));
    }

    public ChangePasswordResult changePassword(Long userId, String currentPassword, String newPassword)
            throws SQLException {
        if (userId == null || currentPassword == null || currentPassword.isEmpty()) {
            return ChangePasswordResult.INVALID_CURRENT_PASSWORD;
        }
        if (!isValidNewPassword(newPassword)) {
            return ChangePasswordResult.INVALID_NEW_PASSWORD;
        }

        Optional<User> user = userDAO.findById(userId);
        if (user.isEmpty() || !"ACTIVE".equalsIgnoreCase(user.get().getStatus())
                || !PasswordHasher.matches(currentPassword, user.get().getPassword())) {
            return ChangePasswordResult.INVALID_CURRENT_PASSWORD;
        }
        if (PasswordHasher.matches(newPassword, user.get().getPassword())) {
            return ChangePasswordResult.SAME_AS_CURRENT;
        }
        return userDAO.updatePassword(userId, PasswordHasher.hash(newPassword))
                ? ChangePasswordResult.CHANGED : ChangePasswordResult.FAILED;
    }

    public static boolean isValidNewPassword(String password) {
        return password != null && password.length() >= 8 && password.length() <= 128;
    }

    private static boolean isValidEmail(String email) {
        return email != null && email.trim().matches("^[A-Za-z0-9+_.-]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private static String generateCode() {
        return String.format(java.util.Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
    }

    public enum RequestResult {
        CODE_SENT,
        EMAIL_NOT_FOUND,
        INVALID_EMAIL,
        RATE_LIMITED,
        EMAIL_DELIVERY_FAILED
    }

    public enum ChangePasswordResult {
        CHANGED,
        INVALID_CURRENT_PASSWORD,
        INVALID_NEW_PASSWORD,
        SAME_AS_CURRENT,
        FAILED
    }
}
