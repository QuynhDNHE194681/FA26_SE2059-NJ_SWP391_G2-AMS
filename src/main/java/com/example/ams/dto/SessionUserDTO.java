/**
 * Chứa thông tin tài khoản được phép lưu trong phiên đã đăng nhập.
 * <p>
 * Tổng quan: hàm khởi tạo sao chép trường công khai từ User; các hàm get
 * cung cấp ID, tên đăng nhập, email, họ tên và vai trò cho trang hiển thị.
 */
package com.example.ams.dto;

import com.example.ams.entity.User;
import java.io.Serializable;

// Chỉ cung cấp trường tài khoản không chứa thông tin bí mật.
public final class SessionUserDTO implements Serializable {

    private final int id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String role;

    // Sao chép các trường được phép hiển thị từ đối tượng User.

    // Chuyển dữ liệu tài khoản sang đối tượng dùng trong phiên đăng nhập.
    //AuthService.java.login()-->
    //AuthenticationFilter.java-->
    //User.java-->
    //--> AuthController.java (qua LoginResult)
    //--> các JSP đọc user/currentUser
    public SessionUserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.role = user.getRole();
    }

    /** Cập nhật thông tin session sau khi lưu họ tên, không đưa mật khẩu vào session. */
    //UserProfileController.java --> SessionUserDTO.java --> các header/JSP.
    public SessionUserDTO(UserProfileDTO profile) {
        this.id = profile.getId();
        this.username = profile.getUsername();
        this.email = profile.getEmail();
        this.fullName = profile.getFullName();
        this.role = profile.getRole();
    }

    // Trả về ID tài khoản trong cơ sở dữ liệu.

    // Cung cấp dữ liệu tài khoản an toàn cho Controller và JSP.
    //SessionUserDTO.java (dữ liệu từ User.java trong hàm khởi tạo)-->
    //--> AuthController.java
    //--> AuthenticationFilter.java
    //--> các JSP đọc user/currentUser
    public int getId() {
        return id;
    }

    // Trả về tên đăng nhập của tài khoản.

    // Cung cấp dữ liệu tài khoản an toàn cho Controller và JSP.
    //SessionUserDTO.java (dữ liệu từ User.java trong hàm khởi tạo)-->
    //--> AuthController.java
    //--> AuthenticationFilter.java
    //--> các JSP đọc user/currentUser
    public String getUsername() {
        return username;
    }

    // Trả về email của tài khoản.

    // Cung cấp dữ liệu tài khoản an toàn cho Controller và JSP.
    //SessionUserDTO.java (dữ liệu từ User.java trong hàm khởi tạo)-->
    //--> AuthController.java
    //--> AuthenticationFilter.java
    //--> các JSP đọc user/currentUser
    public String getEmail() {
        return email;
    }

    // Trả về họ tên dùng để hiển thị.

    // Cung cấp dữ liệu tài khoản an toàn cho Controller và JSP.
    //SessionUserDTO.java (dữ liệu từ User.java trong hàm khởi tạo)-->
    //--> AuthController.java
    //--> AuthenticationFilter.java
    //--> các JSP đọc user/currentUser
    public String getFullName() {
        return fullName;
    }

    // Trả về vai trò hiện tại của tài khoản.

    // Cung cấp dữ liệu tài khoản an toàn cho Controller và JSP.
    //SessionUserDTO.java (dữ liệu từ User.java trong hàm khởi tạo)-->
    //--> AuthController.java
    //--> AuthenticationFilter.java
    //--> các JSP đọc user/currentUser
    public String getRole() {
        return role;
    }
}
