/**
 * Gui email phuc vu xac minh tai khoan va dat lai mat khau
 * <p>
 * Tong quan: send kiem tra cau hinh SMTP, tao ket noi co xac thuc va gui thu
 * ham getPasswordAuthentication trong bo xac thuc cung cap tai khoan SMTP
 */
package com.example.ams.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public final class MailUtil {

    // Ngan khoi tao lop tien ich gui email

    private MailUtil() {}

    /**
     * Gui thu xac minh tai khoan hoac dat lai mat khau
     * Cac phan xu ly trong ham
     * - Doc va kiem tra username, password, host, port cua SMTP
     * - Bat xac thuc, STARTTLS va timeout cho ket noi gui thu
     * - Tao phien SMTP, nguoi gui, nguoi nhan, tieu de va noi dung
     * - Gui bang Transport.send(); loi thu duoc truyen cho Service xu ly

     */
    public static void send(String to, String subject, String body) throws MessagingException {
        if (!AppConfig.getBoolean("app.mail.notify.enabled", true)) {
            throw new MessagingException("Email notifications are disabled by an administrator");
        }
        String username = AppConfig.get("mail.username");
        String password = AppConfig.get("mail.password");
        String host = AppConfig.get("mail.host");
        String port = AppConfig.get("mail.port");

        // Tu choi cau hinh SMTP thieu thong tin ma khong de lo ma xac minh
        if (username == null || username.isBlank()) {
            throw new MessagingException("SMTP configuration is incomplete");
        }
        if (password == null || password.isBlank()) {
            throw new MessagingException("SMTP configuration is incomplete");
        }
        if (host == null || host.isBlank()) {
            throw new MessagingException("SMTP configuration is incomplete");
        }
        if (port == null || port.isBlank()) {
            throw new MessagingException("SMTP configuration is incomplete");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        // author: HuyLQ
        //* HUYLQ THEM *//
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.connectiontimeout", "15000");
        properties.put("mail.smtp.timeout", "15000");
        properties.put("mail.smtp.writetimeout", "15000");
        //* KET THUC HUYLQ *//
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);

        Session session = Session.getInstance(
            properties,
            new Authenticator() {
                // Cung cap ten dang nhap va mat khau SMTP cho phien gui thu

                // Cung cap thong tin xac thuc SMTP cho thu vien gui email
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            }
        );

        Message message = new MimeMessage(session);
        InternetAddress sender = new InternetAddress(username);
        InternetAddress[] recipients = InternetAddress.parse(to);
        message.setFrom(sender);
        message.setRecipients(Message.RecipientType.TO, recipients);
        message.setSubject(subject);
        message.setText(body);
        Transport.send(message);
    }
}
