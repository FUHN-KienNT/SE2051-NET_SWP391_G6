package com.lms.service;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDTO;
import com.lms.model.User;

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
    private static final String ACTIVE_STATUS = "ACTIVE";
    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Optional<User> login(UserDTO userDTO) throws SQLException {
        if (userDTO == null) {
            return Optional.empty();
        }

        return userDAO.findByEmailAndPassword(
                userDTO.getEmail(), userDTO.getPassword());
    }

    public RegisterResult register(UserDTO userDTO) throws SQLException {
        if (userDTO == null) {
            return new RegisterResult(false,
                    Map.of("formError", "Dữ liệu đăng ký không hợp lệ!"));
        }

        Map<String, String> errors =
                new LinkedHashMap<>(userDTO.validateRegistration());
        if (errors.isEmpty() && userDAO.existsByEmail(userDTO.getEmail())) {
            errors.put("emailError", "Email này đã được đăng ký trong hệ thống!");
        }

        if (!errors.isEmpty()) {
            return new RegisterResult(false, errors);
        }

        return new RegisterResult(userDAO.insert(toUser(userDTO)), errors);
    }

    private User toUser(UserDTO userDTO) {
        User user = new User();
        user.setFullName(userDTO.getFullName());
        user.setEmail(userDTO.getEmail());
        user.setPassword(userDTO.getPassword());
        user.setRoleId(STUDENT_ROLE_ID);
        user.setStatus(ACTIVE_STATUS);
        return user;
    }

    public record RegisterResult(boolean created, Map<String, String> errors) {
        public RegisterResult {
            errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
        }
    }
}
