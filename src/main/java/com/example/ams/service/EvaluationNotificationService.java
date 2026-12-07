package com.example.ams.service;

import com.example.ams.dao.EvaluationNotificationDAO;
import com.example.ams.dao.EvaluationNotificationDAO.Evaluated;
import com.example.ams.util.MailUtil;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC18: gửi email báo sinh viên (hoặc cả nhóm) khi giáo viên đã lưu điểm và feedback.
 * Gửi nền (thread riêng) và không bao giờ ném lỗi ra ngoài, để lỗi SMTP không làm hỏng việc chấm điểm.
 */
public class EvaluationNotificationService {

    private static final Logger LOG = Logger.getLogger(EvaluationNotificationService.class.getName());
    private final EvaluationNotificationDAO dao = new EvaluationNotificationDAO();

    /** Gọi ngay sau khi lưu đánh giá thành công. */
    public void notifyEvaluatedAsync(int submissionId) {
        Thread t = new Thread(() -> notifyEvaluated(submissionId), "ams-eval-mail-" + submissionId);
        t.setDaemon(true);
        t.start();
    }

    /** Gửi đồng bộ; trả về số email đã gửi (dùng cho test). */
    public int notifyEvaluated(int submissionId) {
        int sent = 0;
        try {
            Evaluated ev = dao.findEvaluated(submissionId);
            if (ev == null) return 0;
            List<String> to = dao.findRecipientEmails(ev.studentId(), ev.groupId());
            String subject = "[AMS] Bài nộp \"" + ev.assignmentTitle() + "\" đã được chấm điểm";
            String body = "Xin chào,\n\n"
                    + "Giáo viên đã chấm bài nộp của bạn" + (ev.groupId() != null ? " (bài nhóm)" : "") + ".\n\n"
                    + "Lớp: " + ev.classCode() + "\n"
                    + "Assignment: " + ev.assignmentTitle() + "\n"
                    + "Điểm: " + (ev.score() == null ? "-" : String.format("%.2f", ev.score())) + "\n"
                    + "Kết quả: " + (ev.result() == null ? "-" : ev.result()) + "\n"
                    + "Nhận xét: " + (ev.feedback() == null || ev.feedback().isBlank() ? "(không có)" : ev.feedback()) + "\n\n"
                    + "Đăng nhập AMS, mở My Class > Submission Detail để xem chi tiết từng tiêu chí.\n\n"
                    + "AMS - Assignment Management System";
            for (String email : to) {
                try {
                    MailUtil.send(email, subject, body);
                    sent++;
                } catch (Exception e) {
                    LOG.log(Level.WARNING, "Không gửi được email chấm điểm tới " + email, e);
                }
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Không gửi được email chấm điểm cho submission " + submissionId, e);
        }
        return sent;
    }
}

