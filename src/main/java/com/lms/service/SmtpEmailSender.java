package com.lms.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Sends verification messages using SMTP settings supplied outside the repository. */
public class SmtpEmailSender {

    public void sendVerificationCode(String recipient, String verificationCode)
            throws MessagingException {
        send(recipient, "Your LMS verification code", "Hello,\n\n"
                + "Enter this code on the LMS verification page to activate your account:\n\n"
                + verificationCode + "\n\n"
                + "This code expires in 10 minutes and can only be used once.\n\n"
                + "If you did not create this account, you can ignore this email.");
    }

    /** Sends a short-lived, single-use password reset code. */
    public void sendPasswordResetCode(String recipient, String fullName, String resetCode)
            throws MessagingException {
        send(recipient, "Your LMS password reset code", "Hello " + fullName + ",\n\n"
                + "We received a request to reset the password for your LMS account.\n\n"
                + "Enter this code on the password reset page (it expires in 10 minutes and can only be used once):\n\n"
                + resetCode + "\n\n"
                + "If you did not request a password reset, you can ignore this email.");
    }

    /** Sends the one-time local-login password generated for a new Google account. */
    public void sendGoogleLoginPassword(String recipient, String fullName, String password)
            throws MessagingException {
        send(recipient, "Your LMS account is ready", "Hello " + fullName + ",\n\n"
                + "Your LMS account is active. You can sign in with Google or use the details below:\n\n"
                + "Email: " + recipient + "\n"
                + "Temporary password: " + password + "\n\n"
                + "You can change this password after signing in. Keep this email private and delete it after use.\n\n"
                + "If you did not sign in with Google, please contact the LMS support team.");
    }

    /** Gửi thông tin tài khoản vừa được admin tạo cho người dùng kèm đầy đủ thông tin: họ tên, email, mật khẩu, số điện thoại, vai trò, địa chỉ, ghi chú. */
    public void sendAccountCreated(String recipient, String fullName, String email,
            String password, String roleName, String phone, String address, String note) throws MessagingException {
        String phoneStr = (phone == null || phone.isBlank()) ? "Chưa cập nhật" : phone.trim();
        String addressStr = (address == null || address.isBlank()) ? "Chưa cập nhật" : address.trim();
        String noteStr = (note == null || note.isBlank()) ? "Không có" : note.trim();

        String body = "Xin chào " + fullName + ",\n\n"
                + "Tài khoản của bạn trên hệ thống LMS đã được quản trị viên tạo thành công với thông tin chi tiết như sau:\n\n"
                + "• Họ và tên (Full Name): " + fullName + "\n"
                + "• Email đăng nhập: " + email + "\n"
                + "• Mật khẩu khởi tạo (Password): " + password + "\n"
                + "• Số điện thoại (Phone Number): " + phoneStr + "\n"
                + "• Vai trò (Role): " + roleName + "\n"
                + "• Địa chỉ (Address): " + addressStr + "\n"
                + "• Ghi chú (Note): " + noteStr + "\n\n"
                + "Vui lòng đăng nhập hệ thống và đổi lại mật khẩu của bạn để đảm bảo tính bảo mật.\n\n"
                + "Trân trọng,\nBan quản trị hệ thống LMS";

        send(recipient, "Thông tin tài khoản LMS của bạn đã được tạo thành công", body);
    }

    public void sendAccountCreated(String recipient, String fullName, String email,
            String password, String roleName) throws MessagingException {
        sendAccountCreated(recipient, fullName, email, password, roleName, null, null, null);
    }

    /** Thông báo cho người dùng khi admin cập nhật tài khoản. */
    public void sendAccountUpdated(String recipient, String fullName, String details)
            throws MessagingException {
        send(recipient, "Your LMS account has been updated", "Hello " + fullName + ",\n\n"
                + "An administrator has updated your LMS account. Current information:\n\n"
                + details + "\n\n"
                + "If you have any questions, please contact the administrator.");
    }

    private void send(String recipient, String subject, String body) throws MessagingException {
        String host = setting("SMTP_HOST", null);
        String from = setting("MAIL_FROM", null);
        String username = setting("SMTP_USERNAME", "");
        String password = setting("SMTP_PASSWORD", "");
        int port = parsePort(setting("SMTP_PORT", "587"));

        if (host == null || host.isBlank() || from == null || from.isBlank()) {
            throw new IllegalStateException("SMTP_HOST and MAIL_FROM must be configured.");
        }
        if (username.isBlank() != password.isBlank()) {
            throw new IllegalStateException("SMTP_USERNAME and SMTP_PASSWORD must both be set, or both be empty.");
        }

        boolean authenticated = !username.isBlank();
        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", Integer.toString(port));
        properties.put("mail.smtp.auth", Boolean.toString(authenticated));
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Authenticator authenticator = authenticated
                ? new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                }
                : null;
        Session session = Session.getInstance(properties, authenticator);

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient, false));
        message.setSubject(subject, StandardCharsets.UTF_8.name());
        message.setText(body, StandardCharsets.UTF_8.name());
        Transport.send(message);
    }

    private static int parsePort(String value) {
        try {
            int port = Integer.parseInt(value);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("port out of range");
            }
            return port;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("SMTP_PORT must be a valid TCP port.", exception);
        }
    }

    private static String setting(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
