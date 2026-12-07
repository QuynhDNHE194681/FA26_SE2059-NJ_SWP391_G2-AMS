/**
 * Chứa token và thời hạn của phiên đăng nhập trên máy chủ.
 * <p>
 * Tổng quan: record lưu thông tin phiên; isValid kiểm tra trạng thái ACTIVE
 * và thời điểm hết hạn trước khi cho phép truy cập.
 */
package com.example.ams.dto;

import java.time.LocalDateTime;

// Chứa token, tài khoản, thời hạn và trạng thái phiên đăng nhập.
//SessionUtil.java-->
//--> AuthService.java
//--> AuthController.java
//--> AuthenticationFilter.java
public record SessionDTO(
    String token,
    Integer userId,
    LocalDateTime createdAt,
    LocalDateTime expiresAt,
    String status
) {
    // Trả về true khi phiên đang hoạt động và chưa hết hạn.

    // Trả kết quả kiểm tra thời hạn và trạng thái phiên.
    //SessionUtil.java.find()-->
    //--> SessionUtil.java.find()
    public boolean isValid() {
        if (!"ACTIVE".equals(status)) {
            return false;
        }
        if (expiresAt == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (!expiresAt.isAfter(now)) {
            return false;
        }
        return true;
    }
}
