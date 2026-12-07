package com.example.ams.dto;

import com.example.ams.entity.User;
import java.sql.Timestamp;

/** Thông tin đưa sang profile.jsp; không chứa mật khẩu hay mã đăng nhập. */
public class UserProfileDTO {

    private final int id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String role;
    private final Timestamp createdAt;
    private final Timestamp updatedAt;

    /**
     * Sao chép thông tin công khai và thời gian từ tài khoản trong database.
     * UserProfileService.java --> UserProfileDTO.java --> profile.jsp.
     */
    public UserProfileDTO(User user) {
        id = user.getId();
        username = user.getUsername();
        email = user.getEmail();
        fullName = user.getFullName();
        role = user.getRole();
        createdAt = user.getCreatedAt();
        updatedAt = user.getUpdatedAt();
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    /** Lấy chữ cái đầu của tối đa hai từ cuối trong họ tên để hiển thị ảnh đại diện. */
    public String getInitials() {
        String name = fullName;
        if (name == null || name.isBlank()) {
            name = username;
        }
        if (name == null || name.isBlank()) {
            return "U";
        }
        String[] words = name.strip().split("\\s+");
        StringBuilder initials = new StringBuilder();
        int start = Math.max(0, words.length - 2);
        for (int i = start; i < words.length; i++) {
            initials.appendCodePoint(words[i].codePointAt(0));
        }
        return initials.toString().toUpperCase(java.util.Locale.ROOT);
    }
}
