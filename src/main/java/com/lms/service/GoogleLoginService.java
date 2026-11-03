package com.lms.service;

import com.lms.dao.UserDAO;
import com.lms.model.User;
import com.lms.util.PasswordHasher;
import jakarta.mail.MessagingException;

import java.sql.SQLException;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Creates or resolves the local LMS account associated with a verified Google identity. */
public class GoogleLoginService {

    private static final Logger LOGGER = Logger.getLogger(GoogleLoginService.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] TEMP_PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789".toCharArray();

    private final UserDAO userDAO;
    private final SmtpEmailSender emailSender;

    public GoogleLoginService() {
        this(new UserDAO(), new SmtpEmailSender());
    }

    GoogleLoginService(UserDAO userDAO, SmtpEmailSender emailSender) {
        this.userDAO = userDAO;
        this.emailSender = emailSender;
    }

    /** Serializes first-login provisioning so concurrent callbacks cannot email mismatched passwords. */
    public synchronized LoginOutcome signIn(GoogleIdentity identity) throws SQLException {
        if (identity == null || !identity.emailVerified()
                || identity.subject() == null || identity.subject().isBlank()
                || identity.email() == null || identity.email().isBlank()) {
            throw new GoogleLoginException("Không nhận được danh tính Google đã xác minh.");
        }

        String email = identity.email().trim().toLowerCase(Locale.ROOT);
        Optional<User> googleAccount = userDAO.findByGoogleSub(identity.subject());
        if (googleAccount.isPresent()) {
            User user = requireActive(googleAccount.get());
            boolean emailSent = sendPendingTemporaryPassword(user);
            return new LoginOutcome(user, false, emailSent);
        }

        Optional<User> emailAccount = userDAO.findByEmail(email);
        if (emailAccount.isPresent()) {
            User user = linkExistingAccount(emailAccount.get(), identity.subject());
            return new LoginOutcome(user, false, true);
        }

        String temporaryPassword = generateTemporaryPassword();
        String fullName = normalizeName(identity.fullName(), email);
        Optional<User> created;
        try {
            created = userDAO.insertGoogleAccount(fullName, email,
                    PasswordHasher.hash(temporaryPassword), identity.subject());
        } catch (SQLException exception) {
            if (!"23505".equals(exception.getSQLState())) {
                throw exception;
            }
            Optional<User> concurrentGoogleAccount = userDAO.findByGoogleSub(identity.subject());
            if (concurrentGoogleAccount.isPresent()) {
                User user = requireActive(concurrentGoogleAccount.get());
                boolean emailSent = sendPendingTemporaryPassword(user);
                return new LoginOutcome(user, false, emailSent);
            }
            Optional<User> concurrentEmailAccount = userDAO.findByEmail(email);
            if (concurrentEmailAccount.isPresent()) {
                User user = linkExistingAccount(concurrentEmailAccount.get(), identity.subject());
                return new LoginOutcome(user, false, true);
            }
            throw exception;
        }

        if (created.isEmpty()) {
            throw new SQLException("Could not create the Google account.");
        }
        User user = created.get();
        boolean emailSent = sendTemporaryPassword(user, temporaryPassword);
        return new LoginOutcome(user, true, emailSent);
    }
    //Check for account Google nếu trùng với email khác
    private User linkExistingAccount(User user, String googleSub) throws SQLException {
        if ("LOCKED".equalsIgnoreCase(user.getStatus())) {
            throw new GoogleLoginException("Tài khoản này đang bị khóa.");
        }
        if (user.getGoogleSub() != null && !user.getGoogleSub().equals(googleSub)) {
            throw new GoogleLoginException("Email này đã được liên kết với tài khoản Google khác.");
        }
        if (user.getGoogleSub() == null && !userDAO.linkGoogleIdentity(user.getUserId(), googleSub)) {
            throw new GoogleLoginException(
                    "Không thể liên kết Google với tài khoản đang chờ xác minh hoặc đã bị vô hiệu hóa.");
        }
        return userDAO.findByGoogleSub(googleSub)
                .filter(found -> "ACTIVE".equalsIgnoreCase(found.getStatus()))
                .orElseThrow(() -> new GoogleLoginException("Tài khoản chưa thể đăng nhập bằng Google."));
    }

    private User requireActive(User user) {
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new GoogleLoginException("Tài khoản LMS này đang bị vô hiệu hóa.");
        }
        return user;
    }

    private boolean sendPendingTemporaryPassword(User user) throws SQLException {
        if (user.isGooglePasswordEmailSent()) {
            return true;
        }
        String temporaryPassword = generateTemporaryPassword();
        if (!userDAO.replaceUnsentGooglePassword(user.getUserId(), PasswordHasher.hash(temporaryPassword))) {
            return false;
        }
        return sendTemporaryPassword(user, temporaryPassword);
    }

    private boolean sendTemporaryPassword(User user, String temporaryPassword) {
        try {
            emailSender.sendGoogleLoginPassword(user.getEmail(), user.getFullName(), temporaryPassword);
            if (!userDAO.markGooglePasswordEmailSent(user.getUserId())) {
                LOGGER.warning("Google account password email was delivered but its delivery flag was not saved.");
                return false;
            }
            user.setGooglePasswordEmailSent(true);
            return true;
        } catch (MessagingException | SQLException | RuntimeException exception) {
            // Keep the account usable through Google and retry credential delivery on the next Google sign-in.
            LOGGER.log(Level.WARNING, "Could not deliver an LMS Google account password email ({0}).",
                    exception.getClass().getSimpleName());
            return false;
        }
    }
    //Generate {8 random char password
    private static String generateTemporaryPassword() {
        char[] password = new char[8];
        for (int index = 0; index < password.length; index++) {
            password[index] = TEMP_PASSWORD_CHARS[RANDOM.nextInt(TEMP_PASSWORD_CHARS.length)];
        }
        return new String(password);
    }

    private static String normalizeName(String fullName, String email) {
        String normalized = fullName == null || fullName.isBlank()
                ? email.substring(0, email.indexOf('@'))
                : fullName.trim();
        if (normalized.isBlank()) {
            normalized = "Google User";
        }
        return normalized.length() <= 100 ? normalized : normalized.substring(0, 100);
    }

    public record LoginOutcome(User user, boolean newAccount, boolean passwordEmailSent) {
    }

    public static class GoogleLoginException extends RuntimeException {
        public GoogleLoginException(String message) {
            super(message);
        }
    }
}
