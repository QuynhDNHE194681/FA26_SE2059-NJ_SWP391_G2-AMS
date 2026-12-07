package com.example.ams.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Set;

public final class StudentWorkflowValidationUtil {

    private static final Set<String> TASK_ACTIONS = Set.of("create", "update", "advance-status", "delete");
    private static final Set<String> TIME_LOG_ACTIONS = Set.of("create", "update", "delete");
    private static final Set<String> TASK_STATUSES = Set.of("ALL", "PENDING", "IN_PROGRESS", "COMPLETED");
    private static final Set<String> PERIODS = Set.of("ALL", "TODAY", "THIS_WEEK", "THIS_MONTH");

    private StudentWorkflowValidationUtil() {}

    /** HuyLQ update: Kiem tra ID tu request la so nguyen duong */
    public static int positiveId(String value, String fieldName) {
        try {
            int parsed = Integer.parseInt(value == null ? "" : value.trim());
            if (parsed <= 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(fieldName + " must be a positive number.");
        }
    }

    /** HuyLQ update: Kiem tra ID tuy chon va tra null khi nguoi dung khong chon */
    public static Integer optionalPositiveId(String value, String fieldName) {
        return value == null || value.isBlank() ? null : positiveId(value, fieldName);
    }

    /** HuyLQ update: Chuan hoa va gioi han tu khoa tim kiem */
    public static String keyword(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        if (cleaned.length() > 200) {
            throw new IllegalArgumentException("Search text cannot exceed 200 characters.");
        }
        return cleaned.isEmpty() ? null : cleaned;
    }

    /** HuyLQ update: Kiem tra trang thai loc task thuoc danh sach cho phep */
    public static String taskStatus(String value) {
        String cleaned = normalize(value, "ALL");
        if (!TASK_STATUSES.contains(cleaned)) {
            throw new IllegalArgumentException("Invalid task status filter.");
        }
        return cleaned;
    }

    /** HuyLQ update: Kiem tra bo loc thoi gian thuoc danh sach cho phep */
    public static String period(String value) {
        String cleaned = normalize(value, "ALL");
        if (!PERIODS.contains(cleaned)) {
            throw new IllegalArgumentException("Invalid date filter.");
        }
        return cleaned;
    }

    /** HuyLQ update: Kiem tra thao tac task truoc khi controller phan nhanh */
    public static String taskAction(String value) {
        String cleaned = normalize(value, "").toLowerCase(Locale.ROOT);
        if (!TASK_ACTIONS.contains(cleaned)) {
            throw new IllegalArgumentException("Invalid task action.");
        }
        return cleaned;
    }

    /** HuyLQ update: Kiem tra thao tac time log truoc khi controller phan nhanh */
    public static String timeLogAction(String value) {
        String cleaned = normalize(value, "").toLowerCase(Locale.ROOT);
        if (!TIME_LOG_ACTIONS.contains(cleaned)) {
            throw new IllegalArgumentException("Invalid time log action.");
        }
        return cleaned;
    }

    /** HuyLQ update: Doc ngay bat buoc theo dinh dang yyyy-MM-dd */
    public static LocalDate date(String value, String fieldName) {
        try {
            return LocalDate.parse(required(value, fieldName + " is required.", 10));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(fieldName + " is invalid.");
        }
    }

    /** HuyLQ update: Doc gio bat buoc theo dinh dang HH:mm */
    public static LocalTime time(String value, String fieldName) {
        try {
            return LocalTime.parse(required(value, fieldName + " is required.", 8));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(fieldName + " is invalid.");
        }
    }

    /** HuyLQ update: Kiem tra chuoi bat buoc va gioi han do dai */
    public static String required(String value, String message, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        String cleaned = value.trim();
        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException("Value cannot exceed " + maxLength + " characters.");
        }
        return cleaned;
    }

    /** HuyLQ update: Kiem tra chuoi tuy chon va gioi han do dai */
    public static String optional(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String cleaned = value.trim();
        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " cannot exceed " + maxLength + " characters.");
        }
        return cleaned;
    }

    private static String normalize(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim().toUpperCase(Locale.ROOT);
    }
}
