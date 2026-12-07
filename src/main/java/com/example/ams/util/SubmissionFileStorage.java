package com.example.ams.util;

import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Lưu và phát file bài nộp trên ổ đĩa server, nằm NGOÀI thư mục webapp để không
 * ai tải trực tiếp bằng URL.
 * Thư mục gốc: biến môi trường AMS_UPLOAD_DIR, hoặc khóa upload.dir trong
 * application.properties,
 * mặc định ~/ams-uploads. Giá trị lưu ở cột submissions.file_url là đường dẫn
 * tương đối so với thư mục gốc.
 */
public final class SubmissionFileStorage {

    private static final String SEP = "__";

    private SubmissionFileStorage() {
    }

    public static Path root() {
        String dir = System.getenv("AMS_UPLOAD_DIR");
        if (dir == null || dir.isBlank()) {
            dir = AppConfig.get("upload.dir");
        }
        if (dir == null || dir.isBlank()) {
            dir = Paths.get(System.getProperty("user.home"), "ams-uploads").toString();
        }
        return Paths.get(dir).toAbsolutePath().normalize();
    }

    /**
     * Kiểm tra rồi lưu file. Ném IllegalArgumentException với thông báo cho người
     * dùng nếu sai
     * đuôi, rỗng, quá 25MB hoặc nội dung không khớp đuôi.
     *
     * @return đường dẫn tương đối để lưu vào file_url
     */
    public static String save(InputStream raw, long size, String originalName, int assignmentId, int studentId)
            throws IOException {
        String ext = SubmissionRules.allowedExtension(originalName);
        if (ext == null) {
            throw new IllegalArgumentException("Chỉ chấp nhận file .zip hoặc .pdf.");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("File tải lên đang rỗng.");
        }
        if (size > SubmissionRules.maxFileBytes()) {
            throw new IllegalArgumentException("File vượt quá dung lượng tối đa 25MB.");
        }
        try (BufferedInputStream in = new BufferedInputStream(raw)) {
            in.mark(8);
            byte[] head = new byte[8];
            int n = in.readNBytes(head, 0, head.length);
            in.reset();
            if (!SubmissionRules.magicMatches(ext, head, n)) {
                throw new IllegalArgumentException("Nội dung file không đúng định dạng ." + ext + ".");
            }
            String rel = "submissions/" + assignmentId + "/" + studentId + "/"
                    + UUID.randomUUID() + SEP + SubmissionRules.safeFileName(originalName);
            Path target = resolve(rel);
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            return rel;
        }
    }

    /** Ghép đường dẫn tương đối với thư mục gốc, chặn path traversal. */
    public static Path resolve(String relative) {
        Path base = root();
        Path p = base.resolve(relative).normalize();
        if (!p.startsWith(base)) {
            throw new SecurityException("Invalid file path");
        }
        return p;
    }

    public static void deleteQuietly(String relative) {
        try {
            Files.deleteIfExists(resolve(relative));
        } catch (Exception ignored) {
        }
    }

    /** Tên file gốc (đã làm sạch) để hiển thị. */
    public static String displayName(String relative) {
        if (relative == null || relative.isBlank()) {
            return "";
        }
        String name = relative.substring(relative.lastIndexOf('/') + 1);
        int i = name.indexOf(SEP);
        return i >= 0 ? name.substring(i + SEP.length()) : name;
    }

    public static boolean isPdf(String relative) {
        return "pdf".equals(SubmissionRules.allowedExtension(displayName(relative)));
    }

    public static boolean exists(String relative) {
        try {
            return relative != null && !relative.isBlank() && Files.isRegularFile(resolve(relative));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Phát file ra response. PDF được xem trực tiếp (inline) khi inline=true; file
     * khác luôn tải về.
     */
    public static void serve(HttpServletResponse resp, String relative, boolean inline) throws IOException {
        if (!exists(relative)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy file");
            return;
        }
        Path p = resolve(relative);
        boolean pdf = isPdf(relative);
        boolean showInline = inline && pdf;
        String name = displayName(relative);
        resp.setContentType(pdf ? "application/pdf" : "application/octet-stream");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Cache-Control", "private, no-store");
        resp.setContentLengthLong(Files.size(p));
        String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
        resp.setHeader("Content-Disposition",
                (showInline ? "inline" : "attachment") + "; filename=\"" + name + "\"; filename*=UTF-8''" + encoded);
        Files.copy(p, resp.getOutputStream());
    }
}
