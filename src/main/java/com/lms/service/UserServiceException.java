package com.lms.service;

/**
 * Lỗi nghiệp vụ của chức năng quản lý user (System Admin).
 * message được hiển thị trực tiếp cho admin trên JSP.
 */
public class UserServiceException extends Exception {

    /** true nếu lỗi do không tìm thấy user (controller trả 404). */
    private final boolean notFound;

    public UserServiceException(String message) {
        this(message, false);
    }

    public UserServiceException(String message, boolean notFound) {
        super(message);
        this.notFound = notFound;
    }

    public static UserServiceException notFound() {
        return new UserServiceException("User not found", true);
    }

    public boolean isNotFound() {
        return notFound;
    }
}
