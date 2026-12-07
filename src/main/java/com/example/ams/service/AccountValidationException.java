package com.example.ams.service;

/** Chứa tên ô nhập và thông báo để Controller hiển thị lỗi ngay dưới ô đó. */
public class AccountValidationException extends IllegalArgumentException {

    private final String field;

    public AccountValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
