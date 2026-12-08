# AMS – Hệ thống quản lý bài tập nhóm - Dự án nhóm môn SWP391

Ứng dụng web hỗ trợ giảng viên, chuyên gia môn học và sinh viên quản lý lớp, nhóm, bài tập, nộp bài và chấm điểm theo rubric. Đồ án nhóm môn SWP391 (Fall 2026).

## Công nghệ
- Java 17, Jakarta Servlet 6, JSP + JSTL, Maven (đóng gói WAR), Tomcat 10.1
- PostgreSQL (JDBC), kiến trúc Controller – Service – DAO – Entity/DTO
- jBCrypt (băm mật khẩu), Apache POI (nhập Excel), Jackson, Jakarta Mail
- Đăng nhập Google OAuth, captcha, đặt lại mật khẩu có giới hạn số lần

## Vai trò và chức năng
- **Admin:** quản lý người dùng, học kỳ, cài đặt, nhật ký hoạt động, dashboard.
- **Subject Expert:** quản lý môn học, mẫu bài tập và rubric, dashboard chuyên gia.
- **Teacher:** quản lý lớp, nhóm, giao bài, phạm vi bài làm, chấm điểm và nhận xét.
- **Student:** xem lớp/nhóm, bình chọn bài tập, quản lý task, ghi time log, nộp bài.

## Cơ sở dữ liệu
17 bảng, gồm `users, classes, groups, assignment_templates, assignments, assignment_votes, assignment_scopes, tasks, time_logs, submissions, audit_logs`...
Script: `src/main/database/schemaf.sql`, `insertf.sql`, `drop_all.sql`.

## Cách chạy
1. Cài JDK 17, Maven, PostgreSQL, Tomcat 10.1 (hoặc dùng Cargo plugin trong `pom.xml`).
2. Tạo database `ams`, chạy `schemaf.sql` rồi `insertf.sql`.
3. Mở`application.properties`, điền database, SMTP và Google OAuth của bạn.
4. `mvn clean package`, triển khai file WAR, mở `http://localhost:8080/ams`.

## Kiểm thử
- Tài liệu test thủ công (System Test, Integration Test) nằm ở file (WP391 - FALL2026 - GROUP 2-Document.zip) tài liệu của nhóm.
