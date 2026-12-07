/**
 * Chứa tên đăng nhập và mật khẩu do biểu mẫu đăng nhập gửi lên.
 *
 * Tổng quan: record chuyển thông tin đầu vào từ controller sang dịch vụ xác thực.
 */
package com.example.ams.dto;

// Chỉ giữ thông tin đăng nhập trong phạm vi yêu cầu hiện tại.
// Chứa username và mật khẩu đăng nhập.
//AuthController.java.doPost() (dữ liệu từ login.jsp)-->
//--> AuthService.java.login()
public record LoginRequestDTO(String username, String password) {}
