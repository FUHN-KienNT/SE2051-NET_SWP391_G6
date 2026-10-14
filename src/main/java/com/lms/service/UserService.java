package com.lms.service;

import com.lms.dao.UserDAO;
import com.lms.model.Role;
import com.lms.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Nghiệp vụ quản lý user cho System Admin.
 * Luồng: JSP -> UserServlet (controller) -> UserService -> UserDAO.
 */
public class UserService {

    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    public static final int PAGE_SIZE = 10;
    public static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024; // 2MB
    public static final String STATUS_ACTIVE = "ACTIVE";
    /** Trạng thái "deactive": không cho đăng nhập (login chỉ chấp nhận ACTIVE). */
    public static final String STATUS_DEACTIVATED = "LOCKED";

    private static final Set<String> VALID_STATUSES = Set.of("ACTIVE", "INACTIVE", "LOCKED");
    private static final Set<String> AVATAR_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp");

    private final UserDAO userDAO;
    private final SmtpEmailSender emailSender;

    public UserService() {
        this(new UserDAO(), new SmtpEmailSender());
    }

    public UserService(UserDAO userDAO, SmtpEmailSender emailSender) {
        this.userDAO = userDAO;
        this.emailSender = emailSender;
    }

    // =========================
    // DTO trả về cho controller
    // =========================

    /** Kết quả phân trang danh sách user. */
    public record UserPage(List<User> users, int currentPage, int totalPages) {
    }

    /** Ảnh đại diện upload (đã đọc từ request). */
    public record AvatarFile(byte[] data, String contentType) {
    }

    /** Kết quả thao tác thành công: message chính + cảnh báo (vd. gửi mail lỗi). */
    public record Result(String message, String warning) {
    }

    /** Dữ liệu form tạo user. */
    public record CreateUserForm(String fullName, String email, String password,
            String roleId, String status, String phone, String address, String note) {
    }

    /** Dữ liệu form cập nhật user (chỉ các trường được phép sửa). */
    public record UpdateUserForm(String userId, String roleId, String address, String note) {
    }

    // =========================
    // QUERY
    // =========================

    public List<Role> getRoles() {
        return userDAO.findAllRoles();
    }

    /** Tìm kiếm + lọc + phân trang. Tham số không hợp lệ sẽ ném lỗi. */
    public UserPage searchUsers(String search, String roleParam, String status, String pageParam)
            throws UserServiceException {

        search = trim(search);
        status = trim(status);

        Long roleId = null;
        if (!trim(roleParam).isEmpty()) {
            roleId = parseId(roleParam);
            if (roleId == null) {
                throw new UserServiceException("Invalid role ID");
            }
        }

        if (!status.isEmpty() && !VALID_STATUSES.contains(status)) {
            throw new UserServiceException("Invalid status");
        }

        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(trim(pageParam)));
        } catch (NumberFormatException ignored) {
        }

        List<User> users = userDAO.searchUsers(search, roleId, status, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        int total = userDAO.countSearchUsers(search, roleId, status);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

        return new UserPage(users, page, totalPages);
    }

    public User getUser(String idParam) throws UserServiceException, SQLException {
        Long id = parseId(idParam);
        if (id == null) {
            throw new UserServiceException("Invalid user ID");
        }
        return userDAO.findById(id).orElseThrow(UserServiceException::notFound);
    }

    public Optional<AvatarFile> getAvatar(String idParam) throws SQLException {
        Long id = parseId(idParam);
        return id == null
                ? Optional.empty()
                : userDAO.findAvatar(id).map(a -> new AvatarFile(a.data(), a.contentType()));
    }

    // =========================
    // CREATE
    // =========================

    public Result createUser(CreateUserForm form, AvatarFile avatar)
            throws UserServiceException, SQLException {

        String fullName = trim(form.fullName());
        String email = trim(form.email());
        String password = form.password();
        String status = trim(form.status());
        String phone = trim(form.phone());

        if (fullName.isBlank() || email.isBlank()
                || password == null || password.isBlank()
                || trim(form.roleId()).isBlank()) {
            throw new UserServiceException("Please fill in all required fields.");
        }
        if (!isValidEmail(email)) {
            throw new UserServiceException("Invalid email address.");
        }
        if (!phone.isEmpty() && !phone.matches("^0\\d{9,10}$")) {
            throw new UserServiceException("Invalid phone number (10-11 digits, starting with 0).");
        }

        Long roleId = requireValidRole(form.roleId());

        if (userDAO.existsByEmail(email)) {
            throw new UserServiceException("Email already exists.");
        }
        if (status.isBlank()) {
            status = STATUS_ACTIVE;
        }
        if (!VALID_STATUSES.contains(status)) {
            throw new UserServiceException("Invalid account status.");
        }
        validateAvatar(avatar);

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRoleId(roleId);
        user.setStatus(status);
        user.setPhone(emptyToNull(phone));
        user.setAddress(emptyToNull(trim(form.address())));
        user.setNote(emptyToNull(trim(form.note())));

        boolean created = avatar != null
                ? userDAO.insert(user, avatar.data(), avatar.contentType())
                : userDAO.insert(user);
        if (!created) {
            throw new UserServiceException("Could not create user. Please try again.");
        }

        // Gửi thông tin tài khoản về email người dùng
        try {
            emailSender.sendAccountCreated(email, fullName, email, password, roleName(roleId));
            return new Result("User created successfully. Account information has been sent to "
                    + email + ".", null);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not send account email to " + email, e);
            return new Result("User created successfully.",
                    "Could not send account email: " + e.getMessage());
        }
    }

    // =========================
    // UPDATE
    // Không cho sửa: id, full name, email, phone.
    // Cho sửa: role, address, note, avatar.
    // =========================

    public Result updateUser(UpdateUserForm form, AvatarFile avatar)
            throws UserServiceException, SQLException {

        User user = getUser(form.userId());
        Long roleId = requireValidRole(form.roleId());

        String address = trim(form.address());
        if (address.length() > 255) {
            throw new UserServiceException("Address must be at most 255 characters.");
        }
        validateAvatar(avatar);

        user.setRoleId(roleId);
        user.setAddress(emptyToNull(address));
        user.setNote(emptyToNull(trim(form.note())));

        if (!userDAO.updateUser(user)) {
            throw new UserServiceException("Could not update user.");
        }
        if (avatar != null) {
            userDAO.updateAvatar(user.getUserId(), avatar.data(), avatar.contentType());
        }

        // Gửi thông báo cập nhật về email người dùng
        String details = "Full name: " + user.getFullName() + "\n"
                + "Email: " + user.getEmail() + "\n"
                + "Phone: " + nullToDash(user.getPhone()) + "\n"
                + "Role: " + roleName(roleId) + "\n"
                + "Address: " + nullToDash(user.getAddress()) + "\n"
                + "Note: " + nullToDash(user.getNote())
                + (avatar != null ? "\nYour avatar has been changed." : "");
        try {
            emailSender.sendAccountUpdated(user.getEmail(), user.getFullName(), details);
            return new Result("User updated successfully. A notification has been sent to "
                    + user.getEmail() + ".", null);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not send update email to " + user.getEmail(), e);
            return new Result("User updated successfully.",
                    "Could not send notification email: " + e.getMessage());
        }
    }

    // =========================
    // ACTIVE / DEACTIVE
    // =========================

    public Result changeStatus(String idParam, boolean activate, Long currentUserId)
            throws UserServiceException, SQLException {

        User user = getUser(idParam);

        if (!activate && user.getUserId().equals(currentUserId)) {
            throw new UserServiceException("You cannot deactivate your own account.");
        }

        String newStatus = activate ? STATUS_ACTIVE : STATUS_DEACTIVATED;
        if (!userDAO.updateStatus(user.getUserId(), newStatus)) {
            throw new UserServiceException("Could not change account status.");
        }
        return new Result((activate ? "Activated" : "Deactivated")
                + " account " + user.getEmail() + ".", null);
    }

    // =========================
    // VALIDATION / HELPERS
    // =========================

    /** Kiểm tra ảnh đại diện: tối đa 2MB, chỉ JPG/PNG/GIF/WEBP. */
    public void validateAvatar(AvatarFile avatar) throws UserServiceException {
        if (avatar == null) {
            return;
        }
        if (avatar.data().length > MAX_AVATAR_BYTES) {
            throw new UserServiceException("Avatar must be at most 2MB.");
        }
        if (avatar.contentType() == null || !AVATAR_TYPES.contains(avatar.contentType())) {
            throw new UserServiceException("Avatar must be a JPG, PNG, GIF or WEBP image.");
        }
    }

    private Long requireValidRole(String roleParam) throws UserServiceException {
        Long roleId = parseId(roleParam);
        if (roleId == null || getRoles().stream().noneMatch(r -> roleId.equals(r.getRoleId()))) {
            throw new UserServiceException("Please select a valid role.");
        }
        return roleId;
    }

    private String roleName(Long roleId) {
        return getRoles().stream()
                .filter(r -> roleId.equals(r.getRoleId()))
                .map(Role::getRoleName)
                .findFirst()
                .orElse("");
    }

    private static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private static Long parseId(String value) {
        try {
            long id = Long.parseLong(value.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
