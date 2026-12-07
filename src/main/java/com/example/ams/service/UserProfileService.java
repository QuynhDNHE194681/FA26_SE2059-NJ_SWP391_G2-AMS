package com.example.ams.service;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.UserProfileDTO;
import com.example.ams.entity.User;
import java.sql.SQLException;

/** Nghiệp vụ xem hồ sơ và chỉ cập nhật họ tên của tài khoản đang đăng nhập. */
public class UserProfileService {

    private final UserDAO userDAO;

    public UserProfileService() {
        this(new UserDAO());
    }

    public UserProfileService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Đọc hồ sơ bằng ID lấy từ session, kiểm tra tài khoản còn hoạt động và tạo DTO an toàn.
     * UserProfileController.java --> UserDAO.java.findById() --> UserProfileDTO.java.
     */
    public UserProfileDTO getProfile(int userId) throws SQLException {
        User user = userDAO.findById(userId);
        if (user == null || !"ACTIVE".equals(user.getStatus())) {
            throw new IllegalStateException("Account is no longer active.");
        }
        return new UserProfileDTO(user);
    }

    /**
     * Chuẩn hóa họ tên, kiểm tra bắt buộc/tối đa 100 ký tự rồi lưu đúng tài khoản trong session.
     * Username, email và vai trò không được nhận từ biểu mẫu để cập nhật.
     * profile.jsp --> UserProfileController.java --> UserDAO.java.updateFullName() --> profile.jsp.
     */
    public UserProfileDTO updateFullName(int userId, String fullName) throws SQLException {
        if (fullName == null || fullName.isBlank()) {
            throw new AccountValidationException("fullName", "Please enter your full name.");
        }
        String name = fullName.strip();
        if (name.length() > 100) {
            throw new AccountValidationException("fullName", "Full name cannot exceed 100 characters.");
        }
        for (int i = 0; i < name.length(); i++) {
            if (Character.isISOControl(name.charAt(i))) {
                throw new AccountValidationException(
                    "fullName",
                    "Full name cannot contain newline or control characters."
                );
            }
        }
        getProfile(userId);
        if (!userDAO.updateFullName(userId, name)) {
            throw new IllegalStateException("Unable to update account.");
        }
        return getProfile(userId);
    }
}
