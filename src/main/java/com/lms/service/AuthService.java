package com.lms.service;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDTO;
import com.lms.model.User;
import com.lms.util.PasswordHasher;

import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 
 *
 * 
 */
public class AuthService {

    private static final long STUDENT_ROLE_ID = 4L;
    private static final String PENDING_STATUS = "INACTIVE";
    private final UserDAO userDAO;
    private final EmailVerificationService emailVerificationService;

    public AuthService() {
        this(new UserDAO(), new EmailVerificationService());
    }

    AuthService(UserDAO userDAO) {
        this(userDAO, new EmailVerificationService());
    }

    AuthService(UserDAO userDAO, EmailVerificationService emailVerificationService) {
        this.userDAO = userDAO;
        this.emailVerificationService = emailVerificationService;
    }

    public Optional<User> login(UserDTO userDTO) throws SQLException {
        if (userDTO == null) {
            return Optional.empty();
        }
        return authenticate(userDTO.getEmail(), userDTO.getPassword(), "ACTIVE");
    }

    public Optional<User> findPendingEmailVerificationAccount(UserDTO userDTO) throws SQLException {
        if (userDTO == null) {
            return Optional.empty();
        }

        return authenticate(userDTO.getEmail(), userDTO.getPassword(), PENDING_STATUS);
    }
    //Find Status by Email -- INACTIVE or ACTIVE
    private Optional<User> authenticate(String email, String password, String requiredStatus)
            throws SQLException {
        if (email == null || email.isBlank() || password == null) {
            return Optional.empty();
        }
        Optional<User> userOpt = userDAO.findByEmailAndStatus(email, requiredStatus);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        //Unhash and Compare String
        String storedPassword = user.getPassword();
        if (!PasswordHasher.matches(password, storedPassword)) {
            return Optional.empty();
        }

        if (!PasswordHasher.isHashed(storedPassword)) {
            String passwordHash = PasswordHasher.hash(password);
            if (!userDAO.updatePassword(user.getUserId(), passwordHash)) {
                return Optional.empty();
            }
            user.setPassword(passwordHash);
        }
        return Optional.of(user);
    }

    public int getEmailVerificationCooldownSeconds(String email) throws SQLException {
        return emailVerificationService.getResendCooldownSeconds(email);
    }

    public RegisterResult register(UserDTO userDTO) throws SQLException {
        if (userDTO == null) {
            return new RegisterResult(false, false,
                    Map.of("formError", "Dữ liệu đăng ký không hợp lệ!"));
        }

        Map<String, String> errors =
                new LinkedHashMap<>(userDTO.validateRegistration());
        if (errors.isEmpty() && userDAO.existsByEmail(userDTO.getEmail())) {
            errors.put("emailError", "Email này đã được đăng ký trong hệ thống!");
        }

        if (!errors.isEmpty()) {
            return new RegisterResult(false, false, errors);
        }

        try {
            EmailVerificationService.RegistrationOutcome outcome =
                    emailVerificationService.registerPendingUser(toUser(userDTO));
            return new RegisterResult(outcome.accountCreated(), outcome.emailSent(), errors);
        } catch (SQLException exception) {
            // The pre-check gives a friendly error; this also handles concurrent registrations.
            if ("23505".equals(exception.getSQLState())
                    && userDAO.existsByEmail(userDTO.getEmail())) {
                errors.put("emailError", "Email này đã được đăng ký trong hệ thống!");
                return new RegisterResult(false, false, errors);
            }
            throw exception;
        }
    }

    private User toUser(UserDTO userDTO) {
        User user = new User();
        user.setFullName(userDTO.getFullName());
        user.setEmail(userDTO.getEmail());
        user.setPassword(PasswordHasher.hash(userDTO.getPassword()));
        user.setRoleId(STUDENT_ROLE_ID);
        user.setStatus(PENDING_STATUS);
        return user;
    }

    public record RegisterResult(boolean created, boolean emailSent, Map<String, String> errors) {
        public RegisterResult {
            errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
        }
    }

}
