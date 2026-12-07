package com.example.ams.util;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Luật nghiệp vụ thuần (không truy cập DB) cho màn My Class, Assignment
 * Submission
 * và Submission Detail. Tách riêng để dễ kiểm thử.
 */
public final class SubmissionRules {

    public static long maxFileBytes() {
        long configuredBytes = AppConfig.getInt("upload.max.mb", 25) * 1024L * 1024L;
        return Math.max(1L, configuredBytes);
    }
    public static final int MAX_URL_LENGTH = 500;

    private SubmissionRules() {
    }

    public static final String READ_ONLY_CLASS_MESSAGE = "Lớp này đã kết thúc (COMPLETED), bạn chỉ có thể xem lại bài nộp, "
            + "điểm, nhận xét và không thể nộp thêm!";

    /**
     * Được mở My Class Detail: đang học (ACTIVE/ENROLLED) hoặc đã học xong
     * (COMPLETED, chỉ đọc).
     */
    public static boolean canViewClass(String enrollmentStatus) {
        return isActiveEnrollment(enrollmentStatus) || isReadOnlyEnrollment(enrollmentStatus);
    }

    public static boolean isActiveEnrollment(String s) {
        return "ACTIVE".equalsIgnoreCase(s) || "ENROLLED".equalsIgnoreCase(s);
    }

    /** Lớp đã học xong: xem lại được nhưng không nộp. */
    public static boolean isReadOnlyEnrollment(String s) {
        return "COMPLETED".equalsIgnoreCase(s);
    }

    /** Thông báo khi sinh viên không được mở lớp, theo trạng thái ghi danh. */
    public static String classAccessMessage(String enrollmentStatus) {
        if ("PENDING".equalsIgnoreCase(enrollmentStatus)) {
            return "Yêu cầu tham gia lớp đang chờ duyệt. Bạn chưa thể truy cập nội dung lớp.";
        }
        if ("DROPPED".equalsIgnoreCase(enrollmentStatus)) {
            return "Bạn đã rời lớp này nên không thể truy cập nội dung lớp.";
        }
        if (enrollmentStatus == null || enrollmentStatus.isBlank()) {
            return "Bạn chưa được ghi danh vào lớp này.";
        }
        return "Trạng thái ghi danh hiện tại không cho phép bạn truy cập lớp.";
    }

    /**
     * Trạng thái hiển thị của một bài tập với sinh viên.
     * Nếu đã có bài nộp thì lấy theo bài nộp mới nhất (SUBMITTED, SUBMITTED_LATE,
     * EVALUATED).
     * Nếu chưa nộp: CLOSED, NOT_OPEN (chưa đến start_date), OVERDUE (quá hạn, vẫn
     * nộp muộn được) hoặc PENDING.
     */
    public static String displayStatus(String assignmentStatus, LocalDateTime start, LocalDateTime due,
            String latestSubmissionStatus, LocalDateTime now) {
        if (latestSubmissionStatus != null && !latestSubmissionStatus.isBlank()
                && !"DRAFT".equalsIgnoreCase(latestSubmissionStatus)) {
            return normalizeSubmissionStatus(latestSubmissionStatus);
        }
        if ("CLOSED".equalsIgnoreCase(assignmentStatus)) {
            return "CLOSED";
        }
        if (start != null && now.isBefore(start)) {
            return "NOT_OPEN";
        }
        if (due != null && now.isAfter(due)) {
            return "OVERDUE";
        }
        return "PENDING";
    }

    /**
     * Kiểm tra bài tập có đang cho nộp không. Trả về thông báo lỗi, hoặc null nếu
     * được nộp.
     * Quy tắc đã chốt: không nộp trước start_date; sau due_date vẫn nộp
     * (SUBMITTED_LATE)
     * cho đến khi bài tập CLOSED; nộp lại được cho đến khi bài đã được chấm
     * (EVALUATED).
     */
    public static String submitBlockedReason(String assignmentStatus, LocalDateTime start,
            String latestSubmissionStatus, LocalDateTime now) {
        if (!"PUBLISHED".equalsIgnoreCase(assignmentStatus) && !"ACTIVE".equalsIgnoreCase(assignmentStatus)) {
            return "Bài tập đã đóng, không thể nộp bài.";
        }
        if (start != null && now.isBefore(start)) {
            return "Bài tập chưa đến thời gian mở nộp bài.";
        }
        if (isEvaluatedStatus(latestSubmissionStatus)) {
            return "Bài nộp của bạn đã được chấm điểm nên không thể nộp lại.";
        }
        return null;
    }

    public static boolean isEvaluatedStatus(String status) {
        return "EVALUATED".equalsIgnoreCase(status) || "GRADED".equalsIgnoreCase(status);
    }

    public static String normalizeSubmissionStatus(String status) {
        return "GRADED".equalsIgnoreCase(status) ? "EVALUATED" : status.toUpperCase(Locale.ROOT);
    }

    /** SUBMITTED_LATE nếu thời điểm nộp sau hạn nộp, ngược lại SUBMITTED. */
    public static String statusForNewSubmission(LocalDateTime due, LocalDateTime now) {
        return (due != null && now.isAfter(due)) ? "SUBMITTED_LATE" : "SUBMITTED";
    }

    /** Chuỗi "2d 3h 15m" cho thời gian nộp muộn; rỗng nếu không muộn. */
    public static String lateBy(LocalDateTime due, LocalDateTime submittedAt) {
        if (due == null || submittedAt == null || !submittedAt.isAfter(due)) {
            return "";
        }
        Duration d = Duration.between(due, submittedAt);
        long days = d.toDays();
        long hours = d.toHoursPart();
        long minutes = d.toMinutesPart();
        StringBuilder sb = new StringBuilder();
        if (days > 0)
            sb.append(days).append("d ");
        if (days > 0 || hours > 0)
            sb.append(hours).append("h ");
        sb.append(minutes).append("m");
        return sb.toString();
    }

    /**
     * Trả về lỗi nếu link không hợp lệ; null nếu hợp lệ (hoặc để trống). Chỉ nhận
     * http/https.
     */
    public static String validateLink(String link) {
        if (link == null || link.isBlank()) {
            return null;
        }
        String v = link.trim();
        if (v.length() > MAX_URL_LENGTH) {
            return "Link nộp bài tối đa " + MAX_URL_LENGTH + " ký tự.";
        }
        try {
            URI u = new URI(v);
            String scheme = u.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || u.getHost() == null || u.getHost().isBlank()) {
                return "Link phải bắt đầu bằng http:// hoặc https:// và có tên miền hợp lệ.";
            }
        } catch (Exception e) {
            return "Link nộp bài không hợp lệ.";
        }
        return null;
    }

    /**
     * Đuôi file hợp lệ (chữ thường, không dấu chấm) hoặc null nếu không phải
     * .zip/.pdf.
     */
    public static String allowedExtension(String fileName) {
        if (fileName == null) {
            return null;
        }
        String n = fileName.toLowerCase(Locale.ROOT);
        if (n.endsWith(".pdf"))
            return "pdf";
        if (n.endsWith(".zip"))
            return "zip";
        return null;
    }

    /**
     * Kiểm tra nội dung thật của file qua chữ ký đầu file: PDF bắt đầu bằng %PDF,
     * ZIP bằng PK.
     */
    public static boolean magicMatches(String ext, byte[] head, int len) {
        if (len < 4)
            return false;
        if ("pdf".equals(ext)) {
            return head[0] == '%' && head[1] == 'P' && head[2] == 'D' && head[3] == 'F';
        }
        if ("zip".equals(ext)) {
            return head[0] == 'P' && head[1] == 'K';
        }
        return false;
    }

    /**
     * Tên file an toàn để lưu: chỉ giữ chữ, số, dấu chấm, gạch ngang/dưới; tối đa
     * 100 ký tự.
     */
    public static String safeFileName(String original) {
        String base = original == null ? "file" : original.replace('\\', '/');
        int slash = base.lastIndexOf('/');
        if (slash >= 0)
            base = base.substring(slash + 1);
        base = base.replaceAll("[^A-Za-z0-9._-]", "_");
        if (base.isBlank() || base.chars().allMatch(ch -> ch == '.' || ch == '_')) {
            base = "file";
        }
        if (base.length() > 100) {
            int dot = base.lastIndexOf('.');
            String ext = (dot > 0 && base.length() - dot <= 8) ? base.substring(dot) : "";
            base = base.substring(0, 100 - ext.length()) + ext;
        }
        return base;
    }
}
