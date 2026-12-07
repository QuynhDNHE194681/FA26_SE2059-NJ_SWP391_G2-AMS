package com.example.ams.dto;

/**
 * Một dòng dữ liệu từ file Excel import sinh viên.
 * username: mã sinh viên / tên đăng nhập
 * fullName: họ tên đầy đủ (có thể null nếu không cung cấp)
 * email: địa chỉ email (có thể null – sẽ tự sinh)
 */
public record StudentRow(String username, String fullName, String email) {
    /** Tương thích ngược khi chỉ có cột username. */
    public StudentRow(String username) {
        this(username, null, null);
    }
}
