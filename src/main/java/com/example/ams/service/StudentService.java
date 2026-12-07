package com.example.ams.service;

import com.example.ams.dao.StudentDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dto.*;
import com.example.ams.entity.*;
import com.example.ams.util.ExcelImportUtil;
import com.example.ams.util.MailUtil;
import com.example.ams.util.PasswordUtil;
import java.io.InputStream;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

/**
 * Service xử lý các nghiệp vụ quản lý sinh viên trong lớp học (Student Management / Class Enrollment).
 * 
 * @author QuynhDNHE194681
 */
public class StudentService {

    private final StudentDAO dao = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();

    /**
     * Lấy danh sách các tài khoản sinh viên đã đăng ký vào lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public List<User> listStudents(int classId) throws SQLException {
        return dao.findByClass(classId);
    }

    /**
     * Ghi danh (enroll) một sinh viên vào lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public ClassStudent enrollStudent(StudentFormDTO dto) throws SQLException {
        validateEnrollment(dto);
        ClassStudent e = new ClassStudent();
        e.setClassId(dto.classId());
        e.setStudentId(dto.studentId());
        e.setStatus(dto.status() == null ? "ACTIVE" : dto.status());
        dao.save(e);
        e.setClassStudentId(dto.studentId());
        return e;
    }

    /**
     * Kiểm tra tính hợp lệ khi ghi danh sinh viên vào lớp học (không được trùng lặp).
     * 
     * @author QuynhDNHE194681
     */
    public void validateEnrollment(StudentFormDTO dto) throws SQLException {
        if (dto.classId() == null || dto.studentId() == null)
            throw new IllegalArgumentException("Class and student are required.");
        ClassStudent cs = dao.findByClassAndStudent(dto.classId(), dto.studentId());
        if (cs != null) {
            if ("INACTIVE".equalsIgnoreCase(cs.getStatus()) || "DROPPED".equalsIgnoreCase(cs.getStatus())) {
                throw new IllegalArgumentException("Student is already in this class with inactive status. Please reactivate the student instead.");
            }
            throw new IllegalArgumentException("Student is already enrolled in this class.");
        }
    }

    /**
     * Xóa sinh viên khỏi lớp học theo classId và studentId (user_id).
     * 
     * @author QuynhDNHE194681
     */
    public void removeStudent(int classId, int studentId) throws SQLException {
        dao.delete(classId, studentId);
    }

    /**
     * Import danh sách sinh viên từ file Excel (.xlsx, .xls) hoặc CSV vào lớp học.
     * Sử dụng chiến lược batch query để tối ưu hiệu suất:
     *   - 1 query pre-load toàn bộ user khớp username/email thay vì N query đơn lẻ
     *   - 1 query pre-load toàn bộ bản ghi ghi danh của lớp
     *   - Batch INSERT ghi danh nhiều sinh viên cùng lúc
     *   - Gửi email SAU khi hoàn tất tất cả DB operations
     * Tự động tạo tài khoản và gửi email thông báo mật khẩu nếu sinh viên chưa có trên hệ thống.
     *
     * @author QuynhDNHE194681
     */
    public ImportResultDTO importFromExcel(int classId, InputStream file) throws Exception {
        List<StudentRow> rows = ExcelImportUtil.parse(file);
        int ok = 0;
        List<ImportErrorRow> failed = new ArrayList<>();
        Set<String> processedUsernamesInBatch = new HashSet<>();

        // ── BƯỚC 1: Validate format (không cần DB) ─────────────────────────────
        // Dùng record tạm để lưu row đã qua validate format
        record ValidRow(int rowIndex, String uName, String fullName, String email) {}
        List<ValidRow> validRows = new ArrayList<>();
        Set<String> batchUsernames = new LinkedHashSet<>();
        Set<String> batchEmails = new LinkedHashSet<>();

        int rowIndex = 1;
        for (StudentRow row : rows) {
            rowIndex++;
            String uName = row.username() != null ? row.username().trim() : "";
            String fullName = row.fullName() != null ? row.fullName().trim() : null;
            String email = row.email() != null ? row.email().trim() : null;
            String label = !uName.isEmpty() ? uName : (fullName != null ? fullName : ("Row " + rowIndex));

            if (uName.isEmpty()) {
                failed.add(new ImportErrorRow(rowIndex, label, "Missing Student ID (username column is required)."));
                continue;
            }
            if (!uName.matches("^[A-Za-z0-9._-]{3,50}$")) {
                failed.add(new ImportErrorRow(rowIndex, uName, "Invalid Student ID (3–50 characters, letters/numbers/._- only)."));
                continue;
            }
            if (!processedUsernamesInBatch.add(uName.toLowerCase(Locale.ROOT))) {
                failed.add(new ImportErrorRow(rowIndex, uName, "Duplicate entry in import file."));
                continue;
            }
            if (email != null && !email.isEmpty()
                    && !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                failed.add(new ImportErrorRow(rowIndex, uName, "Invalid email format: '" + email + "'."));
                continue;
            }

            validRows.add(new ValidRow(rowIndex, uName, fullName, email));
            batchUsernames.add(uName);
            if (email != null && !email.isEmpty()) batchEmails.add(email.toLowerCase(Locale.ROOT));
        }

        if (validRows.isEmpty()) {
            return new ImportResultDTO(0, failed);
        }

        // ── BƯỚC 2: Batch pre-load users (1 query) ─────────────────────────────
        Map<String, User> userCache = userDAO.findByUsernamesOrEmails(batchUsernames, batchEmails);

        // ── BƯỚC 3: Pre-load enrollments của lớp (1 query) ─────────────────────
        Map<Integer, String> enrolledMap = dao.findEnrolledByClass(classId);

        // ── BƯỚC 4: Tạo tài khoản mới (những sinh viên chưa có trong hệ thống) ─
        // Thu thập danh sách tài khoản cần tạo mới và email cần gửi sau
        record PendingEmail(String to, String subject, String body) {}
        List<PendingEmail> pendingEmails = new ArrayList<>();
        // Map userId → rowIndex để theo dõi lỗi khi tạo tài khoản
        List<Integer> toEnrollIds = new ArrayList<>();
        // Lưu thứ tự row để báo lỗi chính xác
        Map<Integer, ValidRow> rowByIndex = new LinkedHashMap<>();
        for (ValidRow vr : validRows) rowByIndex.put(vr.rowIndex(), vr);

        for (ValidRow vr : validRows) {
            String uName = vr.uName();
            String email = vr.email();
            String fullName = vr.fullName();
            String label = uName;

            try {
                // ── Tra cứu user từ cache ──
                User u = userCache.get(uName.toLowerCase(Locale.ROOT));
                if (u == null && email != null && !email.isEmpty()) {
                    u = userCache.get(email.toLowerCase(Locale.ROOT));
                }

                if (u != null) {
                    // User đã tồn tại — kiểm tra role
                    if (!"STUDENT".equalsIgnoreCase(u.getRole())) {
                        failed.add(new ImportErrorRow(vr.rowIndex(), label,
                                "Account exists with role " + u.getRole() + " (only STUDENT accounts can be enrolled)."));
                        continue;
                    }
                    // Kiểm tra email conflict (username khớp nhưng email khác tài khoản này)
                    if (email != null && !email.isEmpty()
                            && !email.equalsIgnoreCase(u.getEmail())) {
                        // username khớp nhưng email trong file khác → check email thuộc tài khoản khác
                        User byEmail = userCache.get(email.toLowerCase(Locale.ROOT));
                        if (byEmail != null && byEmail.getId() != u.getId()) {
                            failed.add(new ImportErrorRow(vr.rowIndex(), label,
                                    "Email '" + email + "' is already used by an account with role " + byEmail.getRole() + "."));
                            continue;
                        }
                    }
                } else {
                    // User chưa tồn tại → tạo tài khoản mới
                    if (email == null || email.isEmpty()) {
                        failed.add(new ImportErrorRow(vr.rowIndex(), label,
                                "Student does not exist in AMS and no email provided for auto-creation."));
                        continue;
                    }
                    // Double-check trùng email/username từ cache
                    if (userCache.containsKey(email.toLowerCase(Locale.ROOT))) {
                        User byEmail = userCache.get(email.toLowerCase(Locale.ROOT));
                        if (!"STUDENT".equalsIgnoreCase(byEmail.getRole())) {
                            failed.add(new ImportErrorRow(vr.rowIndex(), label,
                                    "Email '" + email + "' is already used by an account with role " + byEmail.getRole() + "."));
                        } else {
                            // Email thuộc STUDENT khác username — dùng tài khoản đó
                            u = byEmail;
                        }
                        if (u == null) continue;
                    }

                    if (u == null) {
                        // Thực sự tạo mới tài khoản
                        String rawPassword = generateRandomPassword(10);
                        String hashedPassword = PasswordUtil.hash(rawPassword);
                        Timestamp now = Timestamp.from(Instant.now());
                        User newUser = new User();
                        newUser.setUsername(uName);
                        newUser.setEmail(email);
                        newUser.setPassword(hashedPassword);
                        newUser.setFullName(fullName != null ? fullName : uName);
                        newUser.setRole("STUDENT");
                        newUser.setStatus("ACTIVE");
                        newUser.setCreatedAt(now);
                        newUser.setUpdatedAt(now);
                        try {
                            int newId = userDAO.save(newUser);
                            newUser.setId(newId);
                            u = newUser;
                            // Cập nhật cache để các dòng sau trong batch không tạo trùng
                            userCache.put(uName.toLowerCase(Locale.ROOT), u);
                            userCache.put(email.toLowerCase(Locale.ROOT), u);
                            // Lưu email để gửi SAU khi xong tất cả DB
                            String subject = "[AMS] Your student account has been created";
                            String body = "Hello " + newUser.getFullName() + ",\n\n"
                                    + "Your AMS student account has been created.\n\n"
                                    + "  Username : " + uName + "\n"
                                    + "  Password : " + rawPassword + "\n\n"
                                    + "Please log in at http://localhost:8888/ams and change your password immediately.\n\n"
                                    + "AMS System";
                            pendingEmails.add(new PendingEmail(email, subject, body));
                        } catch (Exception createEx) {
                            String msg = createEx.getMessage();
                            failed.add(new ImportErrorRow(vr.rowIndex(), label,
                                    "Failed to create account: " + (msg != null && msg.length() > 80 ? msg.substring(0, 80) : msg) + "."));
                            continue;
                        }
                    }
                }

                // ── Kiểm tra trạng thái tài khoản ──
                if (!"ACTIVE".equalsIgnoreCase(u.getStatus())) {
                    failed.add(new ImportErrorRow(vr.rowIndex(), label,
                            "Student account status is " + u.getStatus() + " (ACTIVE required)."));
                    continue;
                }

                // ── Cập nhật fullName nếu thiếu ──
                if (fullName != null && !fullName.isEmpty()
                        && (u.getFullName() == null || u.getFullName().isBlank())) {
                    try {
                        userDAO.updateProfile(u.getId(), fullName, u.getEmail());
                        u.setFullName(fullName);
                    } catch (Exception ignored) {}
                }

                // ── Kiểm tra ghi danh từ enrolledMap (không cần DB) ──
                String enrolledStatus = enrolledMap.get(u.getId());
                if (enrolledStatus != null) {
                    if ("INACTIVE".equalsIgnoreCase(enrolledStatus) || "DROPPED".equalsIgnoreCase(enrolledStatus)) {
                        failed.add(new ImportErrorRow(vr.rowIndex(), uName,
                                "Student is already in class with Inactive status. Please reactivate."));
                    } else {
                        failed.add(new ImportErrorRow(vr.rowIndex(), uName, "Student is already enrolled in this class."));
                    }
                    continue;
                }

                // ── Thêm vào danh sách ghi danh batch ──
                toEnrollIds.add(u.getId());
                // Cập nhật enrolledMap để tránh trùng trong cùng batch
                enrolledMap.put(u.getId(), "ACTIVE");

            } catch (Exception ex) {
                String msg = ex.getMessage();
                failed.add(new ImportErrorRow(vr.rowIndex(), uName,
                        "Processing error: " + (msg != null && msg.length() > 100 ? msg.substring(0, 100) : msg) + "."));
            }
        }

        // ── BƯỚC 5: Batch enroll (1 lần executeBatch) ──────────────────────────
        if (!toEnrollIds.isEmpty()) {
            ok = dao.batchEnroll(classId, toEnrollIds);
        }

        // ── BƯỚC 6: Gửi email SAU khi xong DB (tránh blocking DB connections) ─
        for (PendingEmail pe : pendingEmails) {
            try {
                MailUtil.send(pe.to(), pe.subject(), pe.body());
            } catch (Exception mailEx) {
                // Tìm row tương ứng để gắn warning — chỉ log warning, không xóa khỏi ok
                String shortReason = mailEx.getMessage();
                if (shortReason != null && shortReason.length() > 60) shortReason = shortReason.substring(0, 60);
                failed.add(new ImportErrorRow(0, pe.to(),
                        "Account created but failed to send email: " + shortReason + ". Student can still log in."));
            }
        }

        return new ImportResultDTO(ok, failed);
    }

    /**
     * Sinh ngẫu nhiên mật khẩu bảo mật cho tài khoản sinh viên được tạo tự động.
     * 
     * @author QuynhDNHE194681
     */
    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Tìm thông tin sinh viên theo username.
     * 
     * @author QuynhDNHE194681
     */
    public User findStudentByUsername(String username) throws SQLException {
        return dao.findByUsername(username);
    }

    /**
     * Lấy danh sách thông tin chi tiết các sinh viên trong lớp học kèm từ khóa tìm kiếm.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassStudentDTO> listClassStudents(int classId, String keyword) throws SQLException {
        return dao.findClassStudents(classId, keyword);
    }

    /**
     * Lấy thông tin chi tiết một sinh viên đã ghi danh trong lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public ClassStudentDTO getClassStudentDetail(int classId, int studentId) throws SQLException {
        return dao.findClassStudentDTO(classId, studentId);
    }

    /**
     * Cập nhật trạng thái ghi danh (ACTIVE / INACTIVE) theo classId và studentId.
     * 
     * @author QuynhDNHE194681
     */
    public void updateEnrollmentStatus(int classId, int studentId, String status) throws SQLException {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        dao.updateStatus(classId, studentId, status.trim().toUpperCase());
    }

    /**
     * Cập nhật ghi chú của sinh viên trong lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public void updateEnrollmentNote(int classId, int studentId, String note) throws SQLException {
        dao.updateNote(classId, studentId, note);
    }
}
