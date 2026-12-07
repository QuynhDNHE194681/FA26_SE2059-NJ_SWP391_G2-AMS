/**
 * Biểu diễn tài khoản người dùng dùng trong đăng ký, đăng nhập và xác minh.
 * <p>
 * Tổng quan: hàm khởi tạo tạo đối tượng rỗng; các hàm get đọc và set cập nhật
 * thông tin định danh, mật khẩu, vai trò, trạng thái và thời gian của tài khoản.
 */
package com.example.ams.entity;

/** Ánh xạ một tài khoản với bản ghi người dùng trong cơ sở dữ liệu. */
// Chứa dữ liệu tài khoản trao đổi giữa nghiệp vụ và cơ sở dữ liệu.
//AuthService.java.signUp()-->
//UserDAO.java (kết quả truy vấn)-->
//--> UserDAO.java.registerStudent()
//--> AuthService.java
//--> SessionUserDTO.java
//--> AuthenticationFilter.java
public class User {

    private Integer id;
    private String username;
    private String email;
    private String password;
    private String fullName;
    private String role;
    private String status;
    private java.sql.Timestamp createdAt;
    private java.sql.Timestamp updatedAt;

    // Tạo tài khoản rỗng để nạp dữ liệu từ cơ sở dữ liệu.

    public User() {}

    // Đọc ID tài khoản.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> AuthService.java
    //--> SessionUserDTO.java
    //--> AuthenticationFilter.java
    public Integer getId() {
        return id;
    }

    // Gán ID tài khoản.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setId(Integer id) {
        this.id = id;
    }

    // Đọc tên đăng nhập.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> UserDAO.java
    //--> AuthService.java
    //--> SessionUserDTO.java
    public String getUsername() {
        return username;
    }

    // Gán tên đăng nhập.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setUsername(String username) {
        this.username = username;
    }

    // Đọc địa chỉ email.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> UserDAO.java
    //--> AuthService.java
    //--> SessionUserDTO.java
    public String getEmail() {
        return email;
    }

    // Gán địa chỉ email.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setEmail(String email) {
        this.email = email;
    }

    // Đọc mật khẩu đã băm.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> UserDAO.java
    //--> AuthService.java
    public String getPassword() {
        return password;
    }

    // Gán mật khẩu đã băm.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setPassword(String password) {
        this.password = password;
    }

    // Đọc họ tên người dùng.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> UserDAO.java
    //--> SessionUserDTO.java
    public String getFullName() {
        return fullName;
    }

    // Gán họ tên người dùng.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Đọc vai trò tài khoản.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> AuthService.java
    //--> SessionUserDTO.java
    //--> AuthenticationFilter.java
    public String getRole() {
        return role;
    }

    // Gán vai trò tài khoản.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setRole(String role) {
        this.role = role;
    }

    // Đọc trạng thái tài khoản.

    // Trả trường dữ liệu tài khoản cho lớp đang sử dụng đối tượng User.
    //UserDAO.java.map()/AuthService.java.signUp() (giá trị đã gán trong User)-->
    //--> AuthService.java
    //--> AuthenticationFilter.java
    public String getStatus() {
        return status;
    }

    // Gán trạng thái tài khoản.

    // Nhận và lưu trường dữ liệu của tài khoản vào đối tượng User.
    //AuthService.java.signUp()-->
    //UserDAO.java.map()-->
    //--> User.java (được UserDAO.java/AuthService.java/SessionUserDTO.java đọc qua getter)
    public void setStatus(String status) {
        this.status = status;
    }

    // Đọc thời điểm tạo tài khoản.

    public java.sql.Timestamp getCreatedAt() {
        return createdAt;
    }

    // Gán thời điểm tạo tài khoản.

    public void setCreatedAt(java.sql.Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Đọc thời điểm cập nhật tài khoản.

    public java.sql.Timestamp getUpdatedAt() {
        return updatedAt;
    }

    // Gán thời điểm cập nhật tài khoản.

    public void setUpdatedAt(java.sql.Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
