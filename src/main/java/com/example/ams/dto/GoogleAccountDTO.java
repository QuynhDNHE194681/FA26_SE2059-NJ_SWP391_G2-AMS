/**
 * Chứa danh tính sau khi ID token Google đã được xác minh chữ ký và claim.
 *
 * Tổng quan: record chuyển ID Google, email và tên sang dịch vụ xác thực.
 */
package com.example.ams.dto;

public record GoogleAccountDTO(
    String googleId,
    String email,
    String name,
    boolean emailVerified,
    String hostedDomain
) {}
