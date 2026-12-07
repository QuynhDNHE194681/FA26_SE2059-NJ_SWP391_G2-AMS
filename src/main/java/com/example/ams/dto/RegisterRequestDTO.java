/**
 * Chứa dữ liệu biểu mẫu đăng ký sinh viên, gồm thông tin cá nhân và xác thực.
 *
 * Tổng quan: record chuyển các trường đăng ký, CAPTCHA và trạng thái đồng ý điều khoản
 * từ controller sang dịch vụ kiểm tra, tạo tài khoản.
 */
package com.example.ams.dto;

// Gom các giá trị đăng ký cần thiết cho một yêu cầu tạo tài khoản.
// Chứa dữ liệu form đăng ký do Controller đóng gói.
//AuthController.java.doPost() (dữ liệu từ register.jsp)-->
//--> AuthService.java.signUp()
public record RegisterRequestDTO(
    String fullName,
    String username,
    String email,
    String password,
    String confirmPassword,
    String captcha,
    String expectedCaptcha,
    boolean termsAccepted
) {}
