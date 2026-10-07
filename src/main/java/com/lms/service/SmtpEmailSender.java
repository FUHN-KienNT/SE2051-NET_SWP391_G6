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

    public void sendVerificationEmail(String recipient, String verificationUrl)
            throws MessagingException {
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
        message.setSubject("Verify your LMS account", StandardCharsets.UTF_8.name());
        message.setText("Hello,\n\n"
                + "Please confirm your email address to activate your LMS account.\n"
                + "This link expires in 24 hours and can only be used once:\n\n"
                + verificationUrl + "\n\n"
                + "If you did not create this account, you can ignore this email.",
                StandardCharsets.UTF_8.name());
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
