-- ============================================================
-- DROP ALL TABLES - Xóa sạch toàn bộ schema AMS
-- Chạy file này TRƯỚC khi chạy schemaf.sql + insertf.sql
--
-- Cách dùng:
--   Bước 1: Chạy drop_all.sql
--   Bước 2: Chạy schemaf.sql
--   Bước 3: Chạy insertf.sql
-- ============================================================

BEGIN;

-- Xóa tất cả bảng theo thứ tự từ lá → gốc (tránh lỗi FK)
DROP TABLE IF EXISTS audit_logs            CASCADE;
DROP TABLE IF EXISTS verification_codes    CASCADE;
DROP TABLE IF EXISTS time_logs             CASCADE;
DROP TABLE IF EXISTS tasks                 CASCADE;
DROP TABLE IF EXISTS submissions           CASCADE;
DROP TABLE IF EXISTS assignment_scopes     CASCADE;
DROP TABLE IF EXISTS assignment_votes      CASCADE;
DROP TABLE IF EXISTS assignments           CASCADE;
DROP TABLE IF EXISTS assignment_templates  CASCADE;
DROP TABLE IF EXISTS group_students        CASCADE;
DROP TABLE IF EXISTS groups                CASCADE;
DROP TABLE IF EXISTS class_students        CASCADE;
DROP TABLE IF EXISTS class_subjects        CASCADE;
DROP TABLE IF EXISTS classes               CASCADE;
DROP TABLE IF EXISTS subject_experts       CASCADE;
DROP TABLE IF EXISTS users                 CASCADE;
DROP TABLE IF EXISTS settings              CASCADE;

COMMIT;

