/**
 * Biểu diễn bản ghi mã xác minh của tài khoản.
 *
 * Tổng quan: hàm khởi tạo tạo đối tượng rỗng; các hàm get đọc và set cập nhật
 * ID, mã, mục đích, thời hạn, trạng thái sử dụng và thời điểm tạo.
 */
package com.example.ams.entity;

public class VerificationCode {

    private Integer verificationCodeId;
    private Integer userId;
    private String code;
    private String purpose;
    private java.sql.Timestamp expiresAt;
    private Boolean isUsed;
    private java.sql.Timestamp createdAt;

    // Tạo bản ghi mã xác minh rỗng để nạp dữ liệu.

    public VerificationCode() {}

    // Đọc ID bản ghi mã xác minh.

    public Integer getVerificationCodeId() {
        return verificationCodeId;
    }

    // Gán ID bản ghi mã xác minh.

    public void setVerificationCodeId(Integer verificationCodeId) {
        this.verificationCodeId = verificationCodeId;
    }

    // Đọc ID tài khoản sở hữu mã.

    public Integer getUserId() {
        return userId;
    }

    // Gán ID tài khoản sở hữu mã.

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // Đọc mã xác minh.

    public String getCode() {
        return code;
    }

    // Gán mã xác minh.

    public void setCode(String code) {
        this.code = code;
    }

    // Đọc mục đích sử dụng mã.

    public String getPurpose() {
        return purpose;
    }

    // Gán mục đích sử dụng mã.

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    // Đọc thời điểm mã hết hạn.

    public java.sql.Timestamp getExpiresAt() {
        return expiresAt;
    }

    // Gán thời điểm mã hết hạn.

    public void setExpiresAt(java.sql.Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }

    // Đọc trạng thái đã sử dụng của mã.

    public Boolean getIsUsed() {
        return isUsed;
    }

    // Gán trạng thái đã sử dụng của mã.

    public void setIsUsed(Boolean isUsed) {
        this.isUsed = isUsed;
    }

    // Đọc thời điểm tạo mã.

    public java.sql.Timestamp getCreatedAt() {
        return createdAt;
    }

    // Gán thời điểm tạo mã.

    public void setCreatedAt(java.sql.Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
