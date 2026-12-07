-- AMS complete demonstration data for a FRESH, EMPTY database.
-- Run schemaf.sql first, then this file. No migrations or insertup.sql are required.
-- UTF-8. 23 classes, 30 active students per class (690 students), 30 subject codes.
-- Class list: SE1901-SE1910, SE2001-SE2010, SE2059-SE2061.
-- ALL demo accounts use password123 (BCrypt). admin / expert1 / expert2 / teacher01-teacher08.
-- SE2059 students: student01-student30. Other classes: se1901_01 ... se2010_30.
-- SE2060 / SE2061 students: se2060_01-se2060_30 / se2061_01-se2061_30.
-- teacher01 teaches SWP391; teacher02 teaches PRJ301 in every class.
-- Timeline statuses follow CURRENT_DATE. 2026 and 2027 each contain Spring, Summer, Fall.
-- SE2059-SE2061: only SWP391 stage 2 runs from 2026-11-01 through 2026-12-20.
-- Example links are placeholders, not real uploaded files. No business-rule triggers are installed.
BEGIN;

SET
    LOCAL client_encoding = 'UTF8';

DO $$ BEGIN
 IF EXISTS (SELECT 1 FROM users) OR EXISTS (SELECT 1 FROM classes) OR EXISTS (SELECT 1 FROM settings)
 THEN RAISE EXCEPTION 'insertf.sql requires an empty database. Use a new database and run schemaf.sql first.'; END IF;
END $$;

CREATE TEMP TABLE demo_password ON
COMMIT
DROP AS
SELECT
    crypt ('password123', gen_salt ('bf', 12)) AS hash;

INSERT INTO
    settings (type, code, name, status)
VALUES
    ('ROLE', 'ADMIN', 'Administrator', 'ACTIVE'),
    ('ROLE', 'EXPERT', 'Subject Expert', 'ACTIVE'),
    ('ROLE', 'TEACHER', 'Teacher', 'ACTIVE'),
    ('ROLE', 'STUDENT', 'Student', 'ACTIVE');

INSERT INTO
    settings (type, code, name, start_date, end_date, status)
SELECT
    'SEMESTER',
    term.prefix || right(y::text, 2),
    term.name || ' ' || y,
    make_date(y, term.sm, 1),
    (
        make_date(y, term.em, 1) + INTERVAL '1 month - 1 day'
    )::date,
    CASE
        WHEN CURRENT_DATE < make_date(y, term.sm, 1) THEN 'UPCOMING'
        WHEN CURRENT_DATE > (
            make_date(y, term.em, 1) + INTERVAL '1 month - 1 day'
        )::date THEN 'COMPLETED'
        ELSE 'ACTIVE'
    END
FROM
    generate_series(2026, 2027) y
    CROSS JOIN (
        VALUES
            ('SP', 'Spring', 1, 4),
            ('SU', 'Summer', 5, 8),
            ('FA', 'Fall', 9, 12)
    ) term (prefix, name, sm, em);

INSERT INTO
    settings (
        type,
        code,
        name,
        description,
        category,
        credit,
        status
    )
VALUES
    (
        'SUBJECT',
        'CEA201',
        'Computer Organization and Architecture',
        'Course exercises and assessment for Computer Organization and Architecture',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'CSI104',
        'Introduction to Computer Science',
        'Course exercises and assessment for Introduction to Computer Science',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'MAE101',
        'Mathematics for Engineering',
        'Course exercises and assessment for Mathematics for Engineering',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'PRF192',
        'Programming Fundamentals',
        'Course exercises and assessment for Programming Fundamentals',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SSL101c',
        'Academic Skills for University Success',
        'Course exercises and assessment for Academic Skills for University Success',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'MAD101',
        'Discrete Mathematics',
        'Course exercises and assessment for Discrete Mathematics',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'NWC203c',
        'Computer Networking',
        'Course exercises and assessment for Computer Networking',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'OSG202',
        'Operating Systems',
        'Course exercises and assessment for Operating Systems',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'PRO192',
        'Object-Oriented Programming',
        'Course exercises and assessment for Object-Oriented Programming',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SSG104',
        'Communication and Teamwork Skills',
        'Course exercises and assessment for Communication and Teamwork Skills',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'CSD201',
        'Data Structures and Algorithms',
        'Course exercises and assessment for Data Structures and Algorithms',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'DBI202',
        'Database Systems',
        'Course exercises and assessment for Database Systems',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'JPD113',
        'Elementary Japanese 1',
        'Course exercises and assessment for Elementary Japanese 1',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'LAB211',
        'OOP with Java Lab',
        'Course exercises and assessment for OOP with Java Lab',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'WED201c',
        'Web Design',
        'Course exercises and assessment for Web Design',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'IOT102',
        'Internet of Things',
        'Course exercises and assessment for Internet of Things',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'JPD123',
        'Elementary Japanese 2',
        'Course exercises and assessment for Elementary Japanese 2',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'MAS291',
        'Statistics and Probability',
        'Course exercises and assessment for Statistics and Probability',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'PRJ301',
        'Java Web Application Development',
        'Understand Java web programming with Servlet, JSP and scopes (session, application, request, page). Develop Java websites using MVC with Servlet/Filter controllers, database access and an introductory JPA exercise. Attend at least 80% of contact hours, participate in class, complete instructor tasks and read the textbook in advance. Tools: Tomcat, Java, NetBeans or IntelliJ IDEA, and a relational database.',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SWE201c',
        'Introduction to Software Engineering',
        'Course exercises and assessment for Introduction to Software Engineering',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'FER202',
        'Front-End Web Development with React',
        'Course exercises and assessment for Front-End Web Development with React',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'ITE302c',
        'Ethics in Information Technology',
        'Course exercises and assessment for Ethics in Information Technology',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SWP391',
        'Software Development Project',
        'Tham gia nhóm do giáo viên sắp xếp; chọn đề tài và công nghệ, xin phê duyệt trước triển khai. Tham dự ít nhất 80% số buổi. Phân tích yêu cầu, mô hình hệ thống, thiết kế MVC, cơ sở dữ liệu và UI/UX. Lập trình, quản lý mã nguồn Git, kiểm thử đơn vị/tích hợp, triển khai thử nghiệm và chuẩn bị báo cáo, thuyết trình. Có thể dùng AI để hỗ trợ nhưng phải kiểm tra kết quả và giải thích được sản phẩm.',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SWR302',
        'Software Requirements',
        'Course exercises and assessment for Software Requirements',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'SWT301',
        'Software Testing',
        'Course exercises and assessment for Software Testing',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'ENW492c',
        'Writing Research Papers',
        'Course exercises and assessment for Writing Research Papers',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'OJT202',
        'On-the-Job Training',
        'Course exercises and assessment for On-the-Job Training',
        'Software Engineering',
        '10',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'EXE101',
        'Experiential Entrepreneurship',
        'Course exercises and assessment for Experiential Entrepreneurship',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'MMA301',
        'Mobile Application Development with Android',
        'Course exercises and assessment for Mobile Application Development with Android',
        'Software Engineering',
        '3',
        'ACTIVE'
    ),
    (
        'SUBJECT',
        'PMG201c',
        'Project Management',
        'Course exercises and assessment for Project Management',
        'Software Engineering',
        '3',
        'ACTIVE'
    );

INSERT INTO
    users (
        username,
        email,
        full_name,
        role_id,
        password,
        status
    )
SELECT
    v.username,
    v.username || '@example.com',
    v.name,
    r.setting_id,
    p.hash,
    'ACTIVE'
FROM
    (
        VALUES
            ('admin', 'Lê Quang Huy', 'ADMIN'),
            ('expert1', 'Nguyễn Minh Anh', 'EXPERT'),
            ('expert2', 'Trần Thu Hà', 'EXPERT'),
            ('teacher01', 'Nguyễn Văn Hùng', 'TEACHER'),
            ('teacher02', 'Trần Hoàng Nam', 'TEACHER'),
            ('teacher03', 'Lê Minh Tuấn', 'TEACHER'),
            ('teacher04', 'Phạm Thu Hương', 'TEACHER'),
            ('teacher05', 'Hoàng Đức Anh', 'TEACHER'),
            ('teacher06', 'Đỗ Thị Mai', 'TEACHER'),
            ('teacher07', 'Vũ Quốc Bảo', 'TEACHER'),
            ('teacher08', 'Bùi Ngọc Linh', 'TEACHER')
    ) v (username, name, role)
    JOIN settings r ON r.type = 'ROLE'
    AND r.code = v.role
    CROSS JOIN demo_password p;

INSERT INTO
    subject_experts (
        subject_id,
        user_id,
        acceptance_status,
        responded_at
    )
SELECT
    s.setting_id,
    u.user_id,
    'ACCEPTED',
    CURRENT_TIMESTAMP
FROM
    settings s
    CROSS JOIN users u
WHERE
    s.type = 'SUBJECT'
    AND u.username = 'expert1';

INSERT INTO
    subject_experts (
        subject_id,
        user_id,
        acceptance_status,
        responded_at
    )
SELECT
    s.setting_id,
    u.user_id,
    'ACCEPTED',
    CURRENT_TIMESTAMP
FROM
    settings s
    CROSS JOIN users u
WHERE
    s.code IN (
        'PRJ301',
        'DBI202',
        'FER202',
        'WED201c',
        'MMA301',
        'PMG201c'
    )
    AND s.type = 'SUBJECT'
    AND u.username = 'expert2';

INSERT INTO
    classes (
        semester_id,
        class_code,
        class_name,
        description,
        status
    )
SELECT
    s.setting_id,
    v.code,
    v.code || ' - Software Engineering',
    'Software Engineering class with 30 students',
    CASE
        WHEN s.status = 'COMPLETED' THEN 'COMPLETED'
        WHEN s.status = 'UPCOMING' THEN 'PLANNED'
        ELSE 'ACTIVE'
    END
FROM
    (
        VALUES
            ('SE1901', 'SP26'),
            ('SE1902', 'SP26'),
            ('SE1903', 'SP26'),
            ('SE1904', 'SP26'),
            ('SE1905', 'SU26'),
            ('SE1906', 'SU26'),
            ('SE1907', 'SU26'),
            ('SE1908', 'FA26'),
            ('SE1909', 'FA26'),
            ('SE1910', 'FA26'),
            ('SE2001', 'FA26'),
            ('SE2002', 'FA26'),
            ('SE2003', 'FA26'),
            ('SE2004', 'SP27'),
            ('SE2005', 'SP27'),
            ('SE2006', 'SP27'),
            ('SE2007', 'SP27'),
            ('SE2008', 'SU27'),
            ('SE2009', 'SU27'),
            ('SE2010', 'FA27'),
            ('SE2059', 'FA26'),
            ('SE2060', 'FA26'),
            ('SE2061', 'FA26')
    ) v (code, term)
    JOIN settings s ON s.type = 'SEMESTER'
    AND s.code = v.term;

CREATE TEMP TABLE demo_students (
    username TEXT PRIMARY KEY,
    full_name TEXT,
    class_code TEXT,
    seat INT
) ON
COMMIT
DROP;

INSERT INTO
    demo_students (username, full_name, class_code, seat)
VALUES
    ('student01', 'Trần Thị Thảo', 'SE2059', '1'),
    ('student02', 'Trần Thị Trang', 'SE2059', '2'),
    ('student03', 'Lê Thị Ánh', 'SE2059', '3'),
    ('student04', 'Lê Thị Diễm', 'SE2059', '4'),
    ('student05', 'Lê Thị Hiền', 'SE2059', '5'),
    ('student06', 'Lê Thị Kim', 'SE2059', '6'),
    ('student07', 'Lê Thị Ly', 'SE2059', '7'),
    ('student08', 'Lê Thị Mỹ', 'SE2059', '8'),
    ('student09', 'Lê Thị Oanh', 'SE2059', '9'),
    ('student10', 'Lê Thị Quỳnh', 'SE2059', '10'),
    ('student11', 'Lê Thị Thanh', 'SE2059', '11'),
    ('student12', 'Lê Thị Trinh', 'SE2059', '12'),
    ('student13', 'Phạm Thị Hằng', 'SE2059', '13'),
    ('student14', 'Phạm Thị Huyền', 'SE2059', '14'),
    ('student15', 'Phạm Thị Khánh', 'SE2059', '15'),
    ('student16', 'Phạm Thị Ngân', 'SE2059', '16'),
    ('student17', 'Phạm Thị Nhi', 'SE2059', '17'),
    ('student18', 'Phạm Thị Như', 'SE2059', '18'),
    ('student19', 'Phạm Thị Phúc', 'SE2059', '19'),
    ('student20', 'Phạm Thị Thúy', 'SE2059', '20'),
    ('student21', 'Phạm Thị Vân', 'SE2059', '21'),
    ('student22', 'Phạm Thị Xuân', 'SE2059', '22'),
    ('student23', 'Hoàng Thị Anh', 'SE2059', '23'),
    ('student24', 'Hoàng Thị Chi', 'SE2059', '24'),
    ('student25', 'Hoàng Thị Huệ', 'SE2059', '25'),
    ('student26', 'Hoàng Thị Lan', 'SE2059', '26'),
    ('student27', 'Hoàng Thị Mai', 'SE2059', '27'),
    ('student28', 'Hoàng Thị Nga', 'SE2059', '28'),
    ('student29', 'Hoàng Thị Như', 'SE2059', '29'),
    ('student30', 'Hoàng Thị Quyên', 'SE2059', '30'),
    ('se1901_01', 'Hoàng Thị Tuyết', 'SE1901', '1'),
    ('se1901_02', 'Hoàng Thị Yên', 'SE1901', '2'),
    ('se1901_03', 'Nguyễn Thị Thảo', 'SE1901', '3'),
    ('se1901_04', 'Nguyễn Thị Trang', 'SE1901', '4'),
    ('se1901_05', 'Nguyễn Thị Ánh', 'SE1901', '5'),
    ('se1901_06', 'Nguyễn Thị Diễm', 'SE1901', '6'),
    ('se1901_07', 'Nguyễn Thị Hiền', 'SE1901', '7'),
    ('se1901_08', 'Nguyễn Thị Kim', 'SE1901', '8'),
    ('se1901_09', 'Nguyễn Thị Ly', 'SE1901', '9'),
    ('se1901_10', 'Nguyễn Thị Mỹ', 'SE1901', '10'),
    ('se1901_11', 'Nguyễn Thị Oanh', 'SE1901', '11'),
    ('se1901_12', 'Nguyễn Thị Quỳnh', 'SE1901', '12'),
    ('se1901_13', 'Nguyễn Thị Thanh', 'SE1901', '13'),
    ('se1901_14', 'Nguyễn Thị Trinh', 'SE1901', '14'),
    ('se1901_15', 'Nguyễn Thị Hằng', 'SE1901', '15'),
    ('se1901_16', 'Nguyễn Thị Huyền', 'SE1901', '16'),
    ('se1901_17', 'Nguyễn Thị Khánh', 'SE1901', '17'),
    ('se1901_18', 'Nguyễn Thị Ngân', 'SE1901', '18'),
    ('se1901_19', 'Nguyễn Thị Nhi', 'SE1901', '19'),
    ('se1901_20', 'Nguyễn Thị Như', 'SE1901', '20'),
    ('se1901_21', 'Nguyễn Thị Phúc', 'SE1901', '21'),
    ('se1901_22', 'Nguyễn Thị Thúy', 'SE1901', '22'),
    ('se1901_23', 'Nguyễn Thị Vân', 'SE1901', '23'),
    ('se1901_24', 'Nguyễn Thị Xuân', 'SE1901', '24'),
    ('se1901_25', 'Nguyễn Thị Anh', 'SE1901', '25'),
    ('se1901_26', 'Nguyễn Thị Chi', 'SE1901', '26'),
    ('se1901_27', 'Nguyễn Thị Huệ', 'SE1901', '27'),
    ('se1901_28', 'Nguyễn Thị Lan', 'SE1901', '28'),
    ('se1901_29', 'Nguyễn Thị Mai', 'SE1901', '29'),
    ('se1901_30', 'Nguyễn Thị Nga', 'SE1901', '30'),
    ('se1902_01', 'Nguyễn Thị Quyên', 'SE1902', '1'),
    ('se1902_02', 'Nguyễn Thị Tuyết', 'SE1902', '2'),
    ('se1902_03', 'Nguyễn Thị Yên', 'SE1902', '3'),
    ('se1902_04', 'Nguyễn Thị Linh', 'SE1902', '4'),
    ('se1902_05', 'Nguyễn Thị Hà', 'SE1902', '5'),
    ('se1902_06', 'Nguyễn Thị Vy', 'SE1902', '6'),
    ('se1902_07', 'Nguyễn Thị Hương', 'SE1902', '7'),
    ('se1902_08', 'Nguyễn Thị Ngọc', 'SE1902', '8'),
    ('se1902_09', 'Nguyễn Văn An', 'SE1902', '9'),
    ('se1902_10', 'Nguyễn Văn Bình', 'SE1902', '10'),
    ('se1902_11', 'Nguyễn Văn Cường', 'SE1902', '11'),
    ('se1902_12', 'Nguyễn Văn Dũng', 'SE1902', '12'),
    ('se1902_13', 'Nguyễn Văn Đạt', 'SE1902', '13'),
    ('se1902_14', 'Nguyễn Văn Hải', 'SE1902', '14'),
    ('se1902_15', 'Nguyễn Văn Hiếu', 'SE1902', '15'),
    ('se1902_16', 'Nguyễn Văn Hùng', 'SE1902', '16'),
    ('se1902_17', 'Nguyễn Văn Huy', 'SE1902', '17'),
    ('se1902_18', 'Nguyễn Văn Khang', 'SE1902', '18'),
    ('se1902_19', 'Nguyễn Văn Kiên', 'SE1902', '19'),
    ('se1902_20', 'Nguyễn Văn Long', 'SE1902', '20'),
    ('se1902_21', 'Nguyễn Văn Minh', 'SE1902', '21'),
    ('se1902_22', 'Nguyễn Văn Nam', 'SE1902', '22'),
    ('se1902_23', 'Nguyễn Văn Phong', 'SE1902', '23'),
    ('se1902_24', 'Nguyễn Văn Quang', 'SE1902', '24'),
    ('se1902_25', 'Nguyễn Văn Sơn', 'SE1902', '25'),
    ('se1902_26', 'Nguyễn Văn Thành', 'SE1902', '26'),
    ('se1902_27', 'Nguyễn Văn Tuấn', 'SE1902', '27'),
    ('se1902_28', 'Nguyễn Văn Việt', 'SE1902', '28'),
    ('se1902_29', 'Trần Thị Ánh', 'SE1902', '29'),
    ('se1902_30', 'Trần Thị Diễm', 'SE1902', '30'),
    ('se1903_01', 'Trần Thị Hiền', 'SE1903', '1'),
    ('se1903_02', 'Trần Thị Kim', 'SE1903', '2'),
    ('se1903_03', 'Trần Thị Ly', 'SE1903', '3'),
    ('se1903_04', 'Trần Thị Mỹ', 'SE1903', '4'),
    ('se1903_05', 'Trần Thị Oanh', 'SE1903', '5'),
    ('se1903_06', 'Trần Thị Quỳnh', 'SE1903', '6'),
    ('se1903_07', 'Trần Thị Thanh', 'SE1903', '7'),
    ('se1903_08', 'Trần Thị Trinh', 'SE1903', '8'),
    ('se1903_09', 'Trần Thị Hằng', 'SE1903', '9'),
    ('se1903_10', 'Trần Thị Huyền', 'SE1903', '10'),
    ('se1903_11', 'Trần Thị Khánh', 'SE1903', '11'),
    ('se1903_12', 'Trần Thị Ngân', 'SE1903', '12'),
    ('se1903_13', 'Trần Thị Nhi', 'SE1903', '13'),
    ('se1903_14', 'Trần Thị Như', 'SE1903', '14'),
    ('se1903_15', 'Trần Thị Phúc', 'SE1903', '15'),
    ('se1903_16', 'Trần Thị Thúy', 'SE1903', '16'),
    ('se1903_17', 'Trần Thị Vân', 'SE1903', '17'),
    ('se1903_18', 'Trần Thị Xuân', 'SE1903', '18'),
    ('se1903_19', 'Trần Thị Anh', 'SE1903', '19'),
    ('se1903_20', 'Trần Thị Chi', 'SE1903', '20'),
    ('se1903_21', 'Trần Thị Huệ', 'SE1903', '21'),
    ('se1903_22', 'Trần Thị Lan', 'SE1903', '22'),
    ('se1903_23', 'Trần Thị Mai', 'SE1903', '23'),
    ('se1903_24', 'Trần Thị Nga', 'SE1903', '24'),
    ('se1903_25', 'Trần Thị Quyên', 'SE1903', '25'),
    ('se1903_26', 'Trần Thị Tuyết', 'SE1903', '26'),
    ('se1903_27', 'Trần Thị Yên', 'SE1903', '27'),
    ('se1903_28', 'Trần Thị Linh', 'SE1903', '28'),
    ('se1903_29', 'Trần Thị Hà', 'SE1903', '29'),
    ('se1903_30', 'Trần Thị Vy', 'SE1903', '30'),
    ('se1904_01', 'Trần Thị Hương', 'SE1904', '1'),
    ('se1904_02', 'Trần Thị Ngọc', 'SE1904', '2'),
    ('se1904_03', 'Trần Văn An', 'SE1904', '3'),
    ('se1904_04', 'Trần Văn Bình', 'SE1904', '4'),
    ('se1904_05', 'Trần Văn Cường', 'SE1904', '5'),
    ('se1904_06', 'Trần Văn Dũng', 'SE1904', '6'),
    ('se1904_07', 'Trần Văn Đạt', 'SE1904', '7'),
    ('se1904_08', 'Trần Văn Hải', 'SE1904', '8'),
    ('se1904_09', 'Trần Văn Hiếu', 'SE1904', '9'),
    ('se1904_10', 'Trần Văn Hùng', 'SE1904', '10'),
    ('se1904_11', 'Trần Văn Huy', 'SE1904', '11'),
    ('se1904_12', 'Trần Văn Khang', 'SE1904', '12'),
    ('se1904_13', 'Trần Văn Kiên', 'SE1904', '13'),
    ('se1904_14', 'Trần Văn Long', 'SE1904', '14'),
    ('se1904_15', 'Trần Văn Minh', 'SE1904', '15'),
    ('se1904_16', 'Trần Văn Nam', 'SE1904', '16'),
    ('se1904_17', 'Trần Văn Phong', 'SE1904', '17'),
    ('se1904_18', 'Trần Văn Quang', 'SE1904', '18'),
    ('se1904_19', 'Trần Văn Sơn', 'SE1904', '19'),
    ('se1904_20', 'Trần Văn Thành', 'SE1904', '20'),
    ('se1904_21', 'Trần Văn Tuấn', 'SE1904', '21'),
    ('se1904_22', 'Trần Văn Việt', 'SE1904', '22'),
    ('se1904_23', 'Lê Thị Thảo', 'SE1904', '23'),
    ('se1904_24', 'Lê Thị Trang', 'SE1904', '24'),
    ('se1904_25', 'Lê Thị Hằng', 'SE1904', '25'),
    ('se1904_26', 'Lê Thị Huyền', 'SE1904', '26'),
    ('se1904_27', 'Lê Thị Khánh', 'SE1904', '27'),
    ('se1904_28', 'Lê Thị Ngân', 'SE1904', '28'),
    ('se1904_29', 'Lê Thị Nhi', 'SE1904', '29'),
    ('se1904_30', 'Lê Thị Như', 'SE1904', '30'),
    ('se1905_01', 'Lê Thị Phúc', 'SE1905', '1'),
    ('se1905_02', 'Lê Thị Thúy', 'SE1905', '2'),
    ('se1905_03', 'Lê Thị Vân', 'SE1905', '3'),
    ('se1905_04', 'Lê Thị Xuân', 'SE1905', '4'),
    ('se1905_05', 'Lê Thị Anh', 'SE1905', '5'),
    ('se1905_06', 'Lê Thị Chi', 'SE1905', '6'),
    ('se1905_07', 'Lê Thị Huệ', 'SE1905', '7'),
    ('se1905_08', 'Lê Thị Lan', 'SE1905', '8'),
    ('se1905_09', 'Lê Thị Mai', 'SE1905', '9'),
    ('se1905_10', 'Lê Thị Nga', 'SE1905', '10'),
    ('se1905_11', 'Lê Thị Quyên', 'SE1905', '11'),
    ('se1905_12', 'Lê Thị Tuyết', 'SE1905', '12'),
    ('se1905_13', 'Lê Thị Yên', 'SE1905', '13'),
    ('se1905_14', 'Lê Thị Linh', 'SE1905', '14'),
    ('se1905_15', 'Lê Thị Hà', 'SE1905', '15'),
    ('se1905_16', 'Lê Thị Vy', 'SE1905', '16'),
    ('se1905_17', 'Lê Thị Hương', 'SE1905', '17'),
    ('se1905_18', 'Lê Thị Ngọc', 'SE1905', '18'),
    ('se1905_19', 'Lê Văn An', 'SE1905', '19'),
    ('se1905_20', 'Lê Văn Bình', 'SE1905', '20'),
    ('se1905_21', 'Lê Văn Cường', 'SE1905', '21'),
    ('se1905_22', 'Lê Văn Dũng', 'SE1905', '22'),
    ('se1905_23', 'Lê Văn Đạt', 'SE1905', '23'),
    ('se1905_24', 'Lê Văn Hải', 'SE1905', '24'),
    ('se1905_25', 'Lê Văn Hiếu', 'SE1905', '25'),
    ('se1905_26', 'Lê Văn Hùng', 'SE1905', '26'),
    ('se1905_27', 'Lê Văn Huy', 'SE1905', '27'),
    ('se1905_28', 'Lê Văn Khang', 'SE1905', '28'),
    ('se1905_29', 'Lê Văn Kiên', 'SE1905', '29'),
    ('se1905_30', 'Lê Văn Long', 'SE1905', '30'),
    ('se1906_01', 'Lê Văn Minh', 'SE1906', '1'),
    ('se1906_02', 'Lê Văn Nam', 'SE1906', '2'),
    ('se1906_03', 'Lê Văn Phong', 'SE1906', '3'),
    ('se1906_04', 'Lê Văn Quang', 'SE1906', '4'),
    ('se1906_05', 'Lê Văn Sơn', 'SE1906', '5'),
    ('se1906_06', 'Lê Văn Thành', 'SE1906', '6'),
    ('se1906_07', 'Lê Văn Tuấn', 'SE1906', '7'),
    ('se1906_08', 'Lê Văn Việt', 'SE1906', '8'),
    ('se1906_09', 'Phạm Thị Thảo', 'SE1906', '9'),
    ('se1906_10', 'Phạm Thị Trang', 'SE1906', '10'),
    ('se1906_11', 'Phạm Thị Ánh', 'SE1906', '11'),
    ('se1906_12', 'Phạm Thị Diễm', 'SE1906', '12'),
    ('se1906_13', 'Phạm Thị Hiền', 'SE1906', '13'),
    ('se1906_14', 'Phạm Thị Kim', 'SE1906', '14'),
    ('se1906_15', 'Phạm Thị Ly', 'SE1906', '15'),
    ('se1906_16', 'Phạm Thị Mỹ', 'SE1906', '16'),
    ('se1906_17', 'Phạm Thị Oanh', 'SE1906', '17'),
    ('se1906_18', 'Phạm Thị Quỳnh', 'SE1906', '18'),
    ('se1906_19', 'Phạm Thị Thanh', 'SE1906', '19'),
    ('se1906_20', 'Phạm Thị Trinh', 'SE1906', '20'),
    ('se1906_21', 'Phạm Thị Anh', 'SE1906', '21'),
    ('se1906_22', 'Phạm Thị Chi', 'SE1906', '22'),
    ('se1906_23', 'Phạm Thị Huệ', 'SE1906', '23'),
    ('se1906_24', 'Phạm Thị Lan', 'SE1906', '24'),
    ('se1906_25', 'Phạm Thị Mai', 'SE1906', '25'),
    ('se1906_26', 'Phạm Thị Nga', 'SE1906', '26'),
    ('se1906_27', 'Phạm Thị Quyên', 'SE1906', '27'),
    ('se1906_28', 'Phạm Thị Tuyết', 'SE1906', '28'),
    ('se1906_29', 'Phạm Thị Yên', 'SE1906', '29'),
    ('se1906_30', 'Phạm Thị Linh', 'SE1906', '30'),
    ('se1907_01', 'Phạm Thị Hà', 'SE1907', '1'),
    ('se1907_02', 'Phạm Thị Vy', 'SE1907', '2'),
    ('se1907_03', 'Phạm Thị Hương', 'SE1907', '3'),
    ('se1907_04', 'Phạm Thị Ngọc', 'SE1907', '4'),
    ('se1907_05', 'Phạm Văn An', 'SE1907', '5'),
    ('se1907_06', 'Phạm Văn Bình', 'SE1907', '6'),
    ('se1907_07', 'Phạm Văn Cường', 'SE1907', '7'),
    ('se1907_08', 'Phạm Văn Dũng', 'SE1907', '8'),
    ('se1907_09', 'Phạm Văn Đạt', 'SE1907', '9'),
    ('se1907_10', 'Phạm Văn Hải', 'SE1907', '10'),
    ('se1907_11', 'Phạm Văn Hiếu', 'SE1907', '11'),
    ('se1907_12', 'Phạm Văn Hùng', 'SE1907', '12'),
    ('se1907_13', 'Phạm Văn Huy', 'SE1907', '13'),
    ('se1907_14', 'Phạm Văn Khang', 'SE1907', '14'),
    ('se1907_15', 'Phạm Văn Kiên', 'SE1907', '15'),
    ('se1907_16', 'Phạm Văn Long', 'SE1907', '16'),
    ('se1907_17', 'Phạm Văn Minh', 'SE1907', '17'),
    ('se1907_18', 'Phạm Văn Nam', 'SE1907', '18'),
    ('se1907_19', 'Phạm Văn Phong', 'SE1907', '19'),
    ('se1907_20', 'Phạm Văn Quang', 'SE1907', '20'),
    ('se1907_21', 'Phạm Văn Sơn', 'SE1907', '21'),
    ('se1907_22', 'Phạm Văn Thành', 'SE1907', '22'),
    ('se1907_23', 'Phạm Văn Tuấn', 'SE1907', '23'),
    ('se1907_24', 'Phạm Văn Việt', 'SE1907', '24'),
    ('se1907_25', 'Hoàng Thị Thảo', 'SE1907', '25'),
    ('se1907_26', 'Hoàng Thị Trang', 'SE1907', '26'),
    ('se1907_27', 'Hoàng Thị Ánh', 'SE1907', '27'),
    ('se1907_28', 'Hoàng Thị Diễm', 'SE1907', '28'),
    ('se1907_29', 'Hoàng Thị Hiền', 'SE1907', '29'),
    ('se1907_30', 'Hoàng Thị Kim', 'SE1907', '30'),
    ('se1908_01', 'Hoàng Thị Ly', 'SE1908', '1'),
    ('se1908_02', 'Hoàng Thị Mỹ', 'SE1908', '2'),
    ('se1908_03', 'Hoàng Thị Oanh', 'SE1908', '3'),
    ('se1908_04', 'Hoàng Thị Quỳnh', 'SE1908', '4'),
    ('se1908_05', 'Hoàng Thị Thanh', 'SE1908', '5'),
    ('se1908_06', 'Hoàng Thị Trinh', 'SE1908', '6'),
    ('se1908_07', 'Hoàng Thị Hằng', 'SE1908', '7'),
    ('se1908_08', 'Hoàng Thị Huyền', 'SE1908', '8'),
    ('se1908_09', 'Hoàng Thị Khánh', 'SE1908', '9'),
    ('se1908_10', 'Hoàng Thị Ngân', 'SE1908', '10'),
    ('se1908_11', 'Hoàng Thị Nhi', 'SE1908', '11'),
    ('se1908_12', 'Hoàng Thị Phúc', 'SE1908', '12'),
    ('se1908_13', 'Hoàng Thị Thúy', 'SE1908', '13'),
    ('se1908_14', 'Hoàng Thị Vân', 'SE1908', '14'),
    ('se1908_15', 'Hoàng Thị Xuân', 'SE1908', '15'),
    ('se1908_16', 'Hoàng Thị Linh', 'SE1908', '16'),
    ('se1908_17', 'Hoàng Thị Hà', 'SE1908', '17'),
    ('se1908_18', 'Hoàng Thị Vy', 'SE1908', '18'),
    ('se1908_19', 'Hoàng Thị Hương', 'SE1908', '19'),
    ('se1908_20', 'Hoàng Thị Ngọc', 'SE1908', '20'),
    ('se1908_21', 'Hoàng Văn An', 'SE1908', '21'),
    ('se1908_22', 'Hoàng Văn Bình', 'SE1908', '22'),
    ('se1908_23', 'Hoàng Văn Cường', 'SE1908', '23'),
    ('se1908_24', 'Hoàng Văn Dũng', 'SE1908', '24'),
    ('se1908_25', 'Hoàng Văn Đạt', 'SE1908', '25'),
    ('se1908_26', 'Hoàng Văn Hải', 'SE1908', '26'),
    ('se1908_27', 'Hoàng Văn Hiếu', 'SE1908', '27'),
    ('se1908_28', 'Hoàng Văn Hùng', 'SE1908', '28'),
    ('se1908_29', 'Hoàng Văn Huy', 'SE1908', '29'),
    ('se1908_30', 'Hoàng Văn Khang', 'SE1908', '30'),
    ('se1909_01', 'Hoàng Văn Kiên', 'SE1909', '1'),
    ('se1909_02', 'Hoàng Văn Long', 'SE1909', '2'),
    ('se1909_03', 'Hoàng Văn Minh', 'SE1909', '3'),
    ('se1909_04', 'Hoàng Văn Nam', 'SE1909', '4'),
    ('se1909_05', 'Hoàng Văn Phong', 'SE1909', '5'),
    ('se1909_06', 'Hoàng Văn Quang', 'SE1909', '6'),
    ('se1909_07', 'Hoàng Văn Sơn', 'SE1909', '7'),
    ('se1909_08', 'Hoàng Văn Thành', 'SE1909', '8'),
    ('se1909_09', 'Hoàng Văn Tuấn', 'SE1909', '9'),
    ('se1909_10', 'Hoàng Văn Việt', 'SE1909', '10'),
    ('se1909_11', 'Vũ Thị Thảo', 'SE1909', '11'),
    ('se1909_12', 'Vũ Thị Trang', 'SE1909', '12'),
    ('se1909_13', 'Vũ Thị Ánh', 'SE1909', '13'),
    ('se1909_14', 'Vũ Thị Diễm', 'SE1909', '14'),
    ('se1909_15', 'Vũ Thị Hiền', 'SE1909', '15'),
    ('se1909_16', 'Vũ Thị Kim', 'SE1909', '16'),
    ('se1909_17', 'Vũ Thị Ly', 'SE1909', '17'),
    ('se1909_18', 'Vũ Thị Mỹ', 'SE1909', '18'),
    ('se1909_19', 'Vũ Thị Oanh', 'SE1909', '19'),
    ('se1909_20', 'Vũ Thị Quỳnh', 'SE1909', '20'),
    ('se1909_21', 'Vũ Thị Thanh', 'SE1909', '21'),
    ('se1909_22', 'Vũ Thị Trinh', 'SE1909', '22'),
    ('se1909_23', 'Vũ Thị Hằng', 'SE1909', '23'),
    ('se1909_24', 'Vũ Thị Huyền', 'SE1909', '24'),
    ('se1909_25', 'Vũ Thị Khánh', 'SE1909', '25'),
    ('se1909_26', 'Vũ Thị Ngân', 'SE1909', '26'),
    ('se1909_27', 'Vũ Thị Nhi', 'SE1909', '27'),
    ('se1909_28', 'Vũ Thị Như', 'SE1909', '28'),
    ('se1909_29', 'Vũ Thị Phúc', 'SE1909', '29'),
    ('se1909_30', 'Vũ Thị Thúy', 'SE1909', '30'),
    ('se1910_01', 'Vũ Thị Vân', 'SE1910', '1'),
    ('se1910_02', 'Vũ Thị Xuân', 'SE1910', '2'),
    ('se1910_03', 'Vũ Thị Anh', 'SE1910', '3'),
    ('se1910_04', 'Vũ Thị Chi', 'SE1910', '4'),
    ('se1910_05', 'Vũ Thị Huệ', 'SE1910', '5'),
    ('se1910_06', 'Vũ Thị Lan', 'SE1910', '6'),
    ('se1910_07', 'Vũ Thị Mai', 'SE1910', '7'),
    ('se1910_08', 'Vũ Thị Nga', 'SE1910', '8'),
    ('se1910_09', 'Vũ Thị Quyên', 'SE1910', '9'),
    ('se1910_10', 'Vũ Thị Tuyết', 'SE1910', '10'),
    ('se1910_11', 'Vũ Thị Yên', 'SE1910', '11'),
    ('se1910_12', 'Vũ Thị Linh', 'SE1910', '12'),
    ('se1910_13', 'Vũ Thị Hà', 'SE1910', '13'),
    ('se1910_14', 'Vũ Thị Vy', 'SE1910', '14'),
    ('se1910_15', 'Vũ Thị Hương', 'SE1910', '15'),
    ('se1910_16', 'Vũ Thị Ngọc', 'SE1910', '16'),
    ('se1910_17', 'Vũ Văn An', 'SE1910', '17'),
    ('se1910_18', 'Vũ Văn Bình', 'SE1910', '18'),
    ('se1910_19', 'Vũ Văn Cường', 'SE1910', '19'),
    ('se1910_20', 'Vũ Văn Dũng', 'SE1910', '20'),
    ('se1910_21', 'Vũ Văn Đạt', 'SE1910', '21'),
    ('se1910_22', 'Vũ Văn Hải', 'SE1910', '22'),
    ('se1910_23', 'Vũ Văn Hiếu', 'SE1910', '23'),
    ('se1910_24', 'Vũ Văn Hùng', 'SE1910', '24'),
    ('se1910_25', 'Vũ Văn Huy', 'SE1910', '25'),
    ('se1910_26', 'Vũ Văn Khang', 'SE1910', '26'),
    ('se1910_27', 'Vũ Văn Kiên', 'SE1910', '27'),
    ('se1910_28', 'Vũ Văn Long', 'SE1910', '28'),
    ('se1910_29', 'Vũ Văn Minh', 'SE1910', '29'),
    ('se1910_30', 'Vũ Văn Nam', 'SE1910', '30'),
    ('se2001_01', 'Vũ Văn Phong', 'SE2001', '1'),
    ('se2001_02', 'Vũ Văn Quang', 'SE2001', '2'),
    ('se2001_03', 'Vũ Văn Sơn', 'SE2001', '3'),
    ('se2001_04', 'Vũ Văn Thành', 'SE2001', '4'),
    ('se2001_05', 'Vũ Văn Tuấn', 'SE2001', '5'),
    ('se2001_06', 'Vũ Văn Việt', 'SE2001', '6'),
    ('se2001_07', 'Đặng Thị Thảo', 'SE2001', '7'),
    ('se2001_08', 'Đặng Thị Trang', 'SE2001', '8'),
    ('se2001_09', 'Đặng Thị Ánh', 'SE2001', '9'),
    ('se2001_10', 'Đặng Thị Diễm', 'SE2001', '10'),
    ('se2001_11', 'Đặng Thị Hiền', 'SE2001', '11'),
    ('se2001_12', 'Đặng Thị Kim', 'SE2001', '12'),
    ('se2001_13', 'Đặng Thị Ly', 'SE2001', '13'),
    ('se2001_14', 'Đặng Thị Mỹ', 'SE2001', '14'),
    ('se2001_15', 'Đặng Thị Oanh', 'SE2001', '15'),
    ('se2001_16', 'Đặng Thị Quỳnh', 'SE2001', '16'),
    ('se2001_17', 'Đặng Thị Thanh', 'SE2001', '17'),
    ('se2001_18', 'Đặng Thị Trinh', 'SE2001', '18'),
    ('se2001_19', 'Đặng Thị Hằng', 'SE2001', '19'),
    ('se2001_20', 'Đặng Thị Huyền', 'SE2001', '20'),
    ('se2001_21', 'Đặng Thị Khánh', 'SE2001', '21'),
    ('se2001_22', 'Đặng Thị Ngân', 'SE2001', '22'),
    ('se2001_23', 'Đặng Thị Nhi', 'SE2001', '23'),
    ('se2001_24', 'Đặng Thị Như', 'SE2001', '24'),
    ('se2001_25', 'Đặng Thị Phúc', 'SE2001', '25'),
    ('se2001_26', 'Đặng Thị Thúy', 'SE2001', '26'),
    ('se2001_27', 'Đặng Thị Vân', 'SE2001', '27'),
    ('se2001_28', 'Đặng Thị Xuân', 'SE2001', '28'),
    ('se2001_29', 'Đặng Thị Anh', 'SE2001', '29'),
    ('se2001_30', 'Đặng Thị Chi', 'SE2001', '30'),
    ('se2002_01', 'Đặng Thị Huệ', 'SE2002', '1'),
    ('se2002_02', 'Đặng Thị Lan', 'SE2002', '2'),
    ('se2002_03', 'Đặng Thị Mai', 'SE2002', '3'),
    ('se2002_04', 'Đặng Thị Nga', 'SE2002', '4'),
    ('se2002_05', 'Đặng Thị Quyên', 'SE2002', '5'),
    ('se2002_06', 'Đặng Thị Tuyết', 'SE2002', '6'),
    ('se2002_07', 'Đặng Thị Yên', 'SE2002', '7'),
    ('se2002_08', 'Đặng Thị Linh', 'SE2002', '8'),
    ('se2002_09', 'Đặng Thị Hà', 'SE2002', '9'),
    ('se2002_10', 'Đặng Thị Vy', 'SE2002', '10'),
    ('se2002_11', 'Đặng Thị Hương', 'SE2002', '11'),
    ('se2002_12', 'Đặng Thị Ngọc', 'SE2002', '12'),
    ('se2002_13', 'Đặng Văn An', 'SE2002', '13'),
    ('se2002_14', 'Đặng Văn Bình', 'SE2002', '14'),
    ('se2002_15', 'Đặng Văn Cường', 'SE2002', '15'),
    ('se2002_16', 'Đặng Văn Dũng', 'SE2002', '16'),
    ('se2002_17', 'Đặng Văn Đạt', 'SE2002', '17'),
    ('se2002_18', 'Đặng Văn Hải', 'SE2002', '18'),
    ('se2002_19', 'Đặng Văn Hiếu', 'SE2002', '19'),
    ('se2002_20', 'Đặng Văn Hùng', 'SE2002', '20'),
    ('se2002_21', 'Đặng Văn Huy', 'SE2002', '21'),
    ('se2002_22', 'Đặng Văn Khang', 'SE2002', '22'),
    ('se2002_23', 'Đặng Văn Kiên', 'SE2002', '23'),
    ('se2002_24', 'Đặng Văn Long', 'SE2002', '24'),
    ('se2002_25', 'Đặng Văn Minh', 'SE2002', '25'),
    ('se2002_26', 'Đặng Văn Nam', 'SE2002', '26'),
    ('se2002_27', 'Đặng Văn Phong', 'SE2002', '27'),
    ('se2002_28', 'Đặng Văn Quang', 'SE2002', '28'),
    ('se2002_29', 'Đặng Văn Sơn', 'SE2002', '29'),
    ('se2002_30', 'Đặng Văn Thành', 'SE2002', '30'),
    ('se2003_01', 'Đặng Văn Tuấn', 'SE2003', '1'),
    ('se2003_02', 'Đặng Văn Việt', 'SE2003', '2'),
    ('se2003_03', 'Bùi Thị Thảo', 'SE2003', '3'),
    ('se2003_04', 'Bùi Thị Trang', 'SE2003', '4'),
    ('se2003_05', 'Bùi Thị Ánh', 'SE2003', '5'),
    ('se2003_06', 'Bùi Thị Diễm', 'SE2003', '6'),
    ('se2003_07', 'Bùi Thị Hiền', 'SE2003', '7'),
    ('se2003_08', 'Bùi Thị Kim', 'SE2003', '8'),
    ('se2003_09', 'Bùi Thị Ly', 'SE2003', '9'),
    ('se2003_10', 'Bùi Thị Mỹ', 'SE2003', '10'),
    ('se2003_11', 'Bùi Thị Oanh', 'SE2003', '11'),
    ('se2003_12', 'Bùi Thị Quỳnh', 'SE2003', '12'),
    ('se2003_13', 'Bùi Thị Thanh', 'SE2003', '13'),
    ('se2003_14', 'Bùi Thị Trinh', 'SE2003', '14'),
    ('se2003_15', 'Bùi Thị Hằng', 'SE2003', '15'),
    ('se2003_16', 'Bùi Thị Huyền', 'SE2003', '16'),
    ('se2003_17', 'Bùi Thị Khánh', 'SE2003', '17'),
    ('se2003_18', 'Bùi Thị Ngân', 'SE2003', '18'),
    ('se2003_19', 'Bùi Thị Nhi', 'SE2003', '19'),
    ('se2003_20', 'Bùi Thị Như', 'SE2003', '20'),
    ('se2003_21', 'Bùi Thị Phúc', 'SE2003', '21'),
    ('se2003_22', 'Bùi Thị Thúy', 'SE2003', '22'),
    ('se2003_23', 'Bùi Thị Vân', 'SE2003', '23'),
    ('se2003_24', 'Bùi Thị Xuân', 'SE2003', '24'),
    ('se2003_25', 'Bùi Thị Anh', 'SE2003', '25'),
    ('se2003_26', 'Bùi Thị Chi', 'SE2003', '26'),
    ('se2003_27', 'Bùi Thị Huệ', 'SE2003', '27'),
    ('se2003_28', 'Bùi Thị Lan', 'SE2003', '28'),
    ('se2003_29', 'Bùi Thị Mai', 'SE2003', '29'),
    ('se2003_30', 'Bùi Thị Nga', 'SE2003', '30'),
    ('se2004_01', 'Bùi Thị Quyên', 'SE2004', '1'),
    ('se2004_02', 'Bùi Thị Tuyết', 'SE2004', '2'),
    ('se2004_03', 'Bùi Thị Yên', 'SE2004', '3'),
    ('se2004_04', 'Bùi Thị Linh', 'SE2004', '4'),
    ('se2004_05', 'Bùi Thị Hà', 'SE2004', '5'),
    ('se2004_06', 'Bùi Thị Vy', 'SE2004', '6'),
    ('se2004_07', 'Bùi Thị Hương', 'SE2004', '7'),
    ('se2004_08', 'Bùi Thị Ngọc', 'SE2004', '8'),
    ('se2004_09', 'Bùi Văn An', 'SE2004', '9'),
    ('se2004_10', 'Bùi Văn Bình', 'SE2004', '10'),
    ('se2004_11', 'Bùi Văn Cường', 'SE2004', '11'),
    ('se2004_12', 'Bùi Văn Dũng', 'SE2004', '12'),
    ('se2004_13', 'Bùi Văn Đạt', 'SE2004', '13'),
    ('se2004_14', 'Bùi Văn Hải', 'SE2004', '14'),
    ('se2004_15', 'Bùi Văn Hiếu', 'SE2004', '15'),
    ('se2004_16', 'Bùi Văn Hùng', 'SE2004', '16'),
    ('se2004_17', 'Bùi Văn Huy', 'SE2004', '17'),
    ('se2004_18', 'Bùi Văn Khang', 'SE2004', '18'),
    ('se2004_19', 'Bùi Văn Kiên', 'SE2004', '19'),
    ('se2004_20', 'Bùi Văn Long', 'SE2004', '20'),
    ('se2004_21', 'Bùi Văn Minh', 'SE2004', '21'),
    ('se2004_22', 'Bùi Văn Nam', 'SE2004', '22'),
    ('se2004_23', 'Bùi Văn Phong', 'SE2004', '23'),
    ('se2004_24', 'Bùi Văn Quang', 'SE2004', '24'),
    ('se2004_25', 'Bùi Văn Sơn', 'SE2004', '25'),
    ('se2004_26', 'Bùi Văn Thành', 'SE2004', '26'),
    ('se2004_27', 'Bùi Văn Tuấn', 'SE2004', '27'),
    ('se2004_28', 'Bùi Văn Việt', 'SE2004', '28'),
    ('se2004_29', 'Đỗ Thị Thảo', 'SE2004', '29'),
    ('se2004_30', 'Đỗ Thị Trang', 'SE2004', '30'),
    ('se2005_01', 'Đỗ Thị Ánh', 'SE2005', '1'),
    ('se2005_02', 'Đỗ Thị Diễm', 'SE2005', '2'),
    ('se2005_03', 'Đỗ Thị Hiền', 'SE2005', '3'),
    ('se2005_04', 'Đỗ Thị Kim', 'SE2005', '4'),
    ('se2005_05', 'Đỗ Thị Ly', 'SE2005', '5'),
    ('se2005_06', 'Đỗ Thị Mỹ', 'SE2005', '6'),
    ('se2005_07', 'Đỗ Thị Oanh', 'SE2005', '7'),
    ('se2005_08', 'Đỗ Thị Quỳnh', 'SE2005', '8'),
    ('se2005_09', 'Đỗ Thị Thanh', 'SE2005', '9'),
    ('se2005_10', 'Đỗ Thị Trinh', 'SE2005', '10'),
    ('se2005_11', 'Đỗ Thị Hằng', 'SE2005', '11'),
    ('se2005_12', 'Đỗ Thị Huyền', 'SE2005', '12'),
    ('se2005_13', 'Đỗ Thị Khánh', 'SE2005', '13'),
    ('se2005_14', 'Đỗ Thị Ngân', 'SE2005', '14'),
    ('se2005_15', 'Đỗ Thị Nhi', 'SE2005', '15'),
    ('se2005_16', 'Đỗ Thị Như', 'SE2005', '16'),
    ('se2005_17', 'Đỗ Thị Phúc', 'SE2005', '17'),
    ('se2005_18', 'Đỗ Thị Thúy', 'SE2005', '18'),
    ('se2005_19', 'Đỗ Thị Vân', 'SE2005', '19'),
    ('se2005_20', 'Đỗ Thị Xuân', 'SE2005', '20'),
    ('se2005_21', 'Đỗ Thị Anh', 'SE2005', '21'),
    ('se2005_22', 'Đỗ Thị Chi', 'SE2005', '22'),
    ('se2005_23', 'Đỗ Thị Huệ', 'SE2005', '23'),
    ('se2005_24', 'Đỗ Thị Lan', 'SE2005', '24'),
    ('se2005_25', 'Đỗ Thị Mai', 'SE2005', '25'),
    ('se2005_26', 'Đỗ Thị Nga', 'SE2005', '26'),
    ('se2005_27', 'Đỗ Thị Quyên', 'SE2005', '27'),
    ('se2005_28', 'Đỗ Thị Tuyết', 'SE2005', '28'),
    ('se2005_29', 'Đỗ Thị Yên', 'SE2005', '29'),
    ('se2005_30', 'Đỗ Thị Linh', 'SE2005', '30'),
    ('se2006_01', 'Đỗ Thị Hà', 'SE2006', '1'),
    ('se2006_02', 'Đỗ Thị Vy', 'SE2006', '2'),
    ('se2006_03', 'Đỗ Thị Hương', 'SE2006', '3'),
    ('se2006_04', 'Đỗ Thị Ngọc', 'SE2006', '4'),
    ('se2006_05', 'Đỗ Văn An', 'SE2006', '5'),
    ('se2006_06', 'Đỗ Văn Bình', 'SE2006', '6'),
    ('se2006_07', 'Đỗ Văn Cường', 'SE2006', '7'),
    ('se2006_08', 'Đỗ Văn Dũng', 'SE2006', '8'),
    ('se2006_09', 'Đỗ Văn Đạt', 'SE2006', '9'),
    ('se2006_10', 'Đỗ Văn Hải', 'SE2006', '10'),
    ('se2006_11', 'Đỗ Văn Hiếu', 'SE2006', '11'),
    ('se2006_12', 'Đỗ Văn Hùng', 'SE2006', '12'),
    ('se2006_13', 'Đỗ Văn Huy', 'SE2006', '13'),
    ('se2006_14', 'Đỗ Văn Khang', 'SE2006', '14'),
    ('se2006_15', 'Đỗ Văn Kiên', 'SE2006', '15'),
    ('se2006_16', 'Đỗ Văn Long', 'SE2006', '16'),
    ('se2006_17', 'Đỗ Văn Minh', 'SE2006', '17'),
    ('se2006_18', 'Đỗ Văn Nam', 'SE2006', '18'),
    ('se2006_19', 'Đỗ Văn Phong', 'SE2006', '19'),
    ('se2006_20', 'Đỗ Văn Quang', 'SE2006', '20'),
    ('se2006_21', 'Đỗ Văn Sơn', 'SE2006', '21'),
    ('se2006_22', 'Đỗ Văn Thành', 'SE2006', '22'),
    ('se2006_23', 'Đỗ Văn Tuấn', 'SE2006', '23'),
    ('se2006_24', 'Đỗ Văn Việt', 'SE2006', '24'),
    ('se2006_25', 'Hồ Thị Thảo', 'SE2006', '25'),
    ('se2006_26', 'Hồ Thị Trang', 'SE2006', '26'),
    ('se2006_27', 'Hồ Thị Ánh', 'SE2006', '27'),
    ('se2006_28', 'Hồ Thị Diễm', 'SE2006', '28'),
    ('se2006_29', 'Hồ Thị Hiền', 'SE2006', '29'),
    ('se2006_30', 'Hồ Thị Kim', 'SE2006', '30'),
    ('se2007_01', 'Hồ Thị Ly', 'SE2007', '1'),
    ('se2007_02', 'Hồ Thị Mỹ', 'SE2007', '2'),
    ('se2007_03', 'Hồ Thị Oanh', 'SE2007', '3'),
    ('se2007_04', 'Hồ Thị Quỳnh', 'SE2007', '4'),
    ('se2007_05', 'Hồ Thị Thanh', 'SE2007', '5'),
    ('se2007_06', 'Hồ Thị Trinh', 'SE2007', '6'),
    ('se2007_07', 'Hồ Thị Hằng', 'SE2007', '7'),
    ('se2007_08', 'Hồ Thị Huyền', 'SE2007', '8'),
    ('se2007_09', 'Hồ Thị Khánh', 'SE2007', '9'),
    ('se2007_10', 'Hồ Thị Ngân', 'SE2007', '10'),
    ('se2007_11', 'Hồ Thị Nhi', 'SE2007', '11'),
    ('se2007_12', 'Hồ Thị Như', 'SE2007', '12'),
    ('se2007_13', 'Hồ Thị Phúc', 'SE2007', '13'),
    ('se2007_14', 'Hồ Thị Thúy', 'SE2007', '14'),
    ('se2007_15', 'Hồ Thị Vân', 'SE2007', '15'),
    ('se2007_16', 'Hồ Thị Xuân', 'SE2007', '16'),
    ('se2007_17', 'Hồ Thị Anh', 'SE2007', '17'),
    ('se2007_18', 'Hồ Thị Chi', 'SE2007', '18'),
    ('se2007_19', 'Hồ Thị Huệ', 'SE2007', '19'),
    ('se2007_20', 'Hồ Thị Lan', 'SE2007', '20'),
    ('se2007_21', 'Hồ Thị Mai', 'SE2007', '21'),
    ('se2007_22', 'Hồ Thị Nga', 'SE2007', '22'),
    ('se2007_23', 'Hồ Thị Quyên', 'SE2007', '23'),
    ('se2007_24', 'Hồ Thị Tuyết', 'SE2007', '24'),
    ('se2007_25', 'Hồ Thị Yên', 'SE2007', '25'),
    ('se2007_26', 'Hồ Thị Linh', 'SE2007', '26'),
    ('se2007_27', 'Hồ Thị Hà', 'SE2007', '27'),
    ('se2007_28', 'Hồ Thị Vy', 'SE2007', '28'),
    ('se2007_29', 'Hồ Thị Hương', 'SE2007', '29'),
    ('se2007_30', 'Hồ Thị Ngọc', 'SE2007', '30'),
    ('se2008_01', 'Hồ Văn An', 'SE2008', '1'),
    ('se2008_02', 'Hồ Văn Bình', 'SE2008', '2'),
    ('se2008_03', 'Hồ Văn Cường', 'SE2008', '3'),
    ('se2008_04', 'Hồ Văn Dũng', 'SE2008', '4'),
    ('se2008_05', 'Hồ Văn Đạt', 'SE2008', '5'),
    ('se2008_06', 'Hồ Văn Hải', 'SE2008', '6'),
    ('se2008_07', 'Hồ Văn Hiếu', 'SE2008', '7'),
    ('se2008_08', 'Hồ Văn Hùng', 'SE2008', '8'),
    ('se2008_09', 'Hồ Văn Huy', 'SE2008', '9'),
    ('se2008_10', 'Hồ Văn Khang', 'SE2008', '10'),
    ('se2008_11', 'Hồ Văn Kiên', 'SE2008', '11'),
    ('se2008_12', 'Hồ Văn Long', 'SE2008', '12'),
    ('se2008_13', 'Hồ Văn Minh', 'SE2008', '13'),
    ('se2008_14', 'Hồ Văn Nam', 'SE2008', '14'),
    ('se2008_15', 'Hồ Văn Phong', 'SE2008', '15'),
    ('se2008_16', 'Hồ Văn Quang', 'SE2008', '16'),
    ('se2008_17', 'Hồ Văn Sơn', 'SE2008', '17'),
    ('se2008_18', 'Hồ Văn Thành', 'SE2008', '18'),
    ('se2008_19', 'Hồ Văn Tuấn', 'SE2008', '19'),
    ('se2008_20', 'Hồ Văn Việt', 'SE2008', '20'),
    ('se2008_21', 'Ngô Thị Thảo', 'SE2008', '21'),
    ('se2008_22', 'Ngô Thị Trang', 'SE2008', '22'),
    ('se2008_23', 'Ngô Thị Ánh', 'SE2008', '23'),
    ('se2008_24', 'Ngô Thị Diễm', 'SE2008', '24'),
    ('se2008_25', 'Ngô Thị Hiền', 'SE2008', '25'),
    ('se2008_26', 'Ngô Thị Kim', 'SE2008', '26'),
    ('se2008_27', 'Ngô Thị Ly', 'SE2008', '27'),
    ('se2008_28', 'Ngô Thị Mỹ', 'SE2008', '28'),
    ('se2008_29', 'Ngô Thị Oanh', 'SE2008', '29'),
    ('se2008_30', 'Ngô Thị Quỳnh', 'SE2008', '30'),
    ('se2009_01', 'Ngô Thị Thanh', 'SE2009', '1'),
    ('se2009_02', 'Ngô Thị Trinh', 'SE2009', '2'),
    ('se2009_03', 'Ngô Thị Hằng', 'SE2009', '3'),
    ('se2009_04', 'Ngô Thị Huyền', 'SE2009', '4'),
    ('se2009_05', 'Ngô Thị Khánh', 'SE2009', '5'),
    ('se2009_06', 'Ngô Thị Ngân', 'SE2009', '6'),
    ('se2009_07', 'Ngô Thị Nhi', 'SE2009', '7'),
    ('se2009_08', 'Ngô Thị Như', 'SE2009', '8'),
    ('se2009_09', 'Ngô Thị Phúc', 'SE2009', '9'),
    ('se2009_10', 'Ngô Thị Thúy', 'SE2009', '10'),
    ('se2009_11', 'Ngô Thị Vân', 'SE2009', '11'),
    ('se2009_12', 'Ngô Thị Xuân', 'SE2009', '12'),
    ('se2009_13', 'Ngô Thị Anh', 'SE2009', '13'),
    ('se2009_14', 'Ngô Thị Chi', 'SE2009', '14'),
    ('se2009_15', 'Ngô Thị Huệ', 'SE2009', '15'),
    ('se2009_16', 'Ngô Thị Lan', 'SE2009', '16'),
    ('se2009_17', 'Ngô Thị Mai', 'SE2009', '17'),
    ('se2009_18', 'Ngô Thị Nga', 'SE2009', '18'),
    ('se2009_19', 'Ngô Thị Quyên', 'SE2009', '19'),
    ('se2009_20', 'Ngô Thị Tuyết', 'SE2009', '20'),
    ('se2009_21', 'Ngô Thị Yên', 'SE2009', '21'),
    ('se2009_22', 'Ngô Thị Linh', 'SE2009', '22'),
    ('se2009_23', 'Ngô Thị Hà', 'SE2009', '23'),
    ('se2009_24', 'Ngô Thị Vy', 'SE2009', '24'),
    ('se2009_25', 'Ngô Thị Hương', 'SE2009', '25'),
    ('se2009_26', 'Ngô Thị Ngọc', 'SE2009', '26'),
    ('se2009_27', 'Ngô Văn An', 'SE2009', '27'),
    ('se2009_28', 'Ngô Văn Bình', 'SE2009', '28'),
    ('se2009_29', 'Ngô Văn Cường', 'SE2009', '29'),
    ('se2009_30', 'Ngô Văn Dũng', 'SE2009', '30'),
    ('se2010_01', 'Ngô Văn Đạt', 'SE2010', '1'),
    ('se2010_02', 'Ngô Văn Hải', 'SE2010', '2'),
    ('se2010_03', 'Ngô Văn Hiếu', 'SE2010', '3'),
    ('se2010_04', 'Ngô Văn Hùng', 'SE2010', '4'),
    ('se2010_05', 'Ngô Văn Huy', 'SE2010', '5'),
    ('se2010_06', 'Ngô Văn Khang', 'SE2010', '6'),
    ('se2010_07', 'Ngô Văn Kiên', 'SE2010', '7'),
    ('se2010_08', 'Ngô Văn Long', 'SE2010', '8'),
    ('se2010_09', 'Ngô Văn Minh', 'SE2010', '9'),
    ('se2010_10', 'Ngô Văn Nam', 'SE2010', '10'),
    ('se2010_11', 'Ngô Văn Phong', 'SE2010', '11'),
    ('se2010_12', 'Ngô Văn Quang', 'SE2010', '12'),
    ('se2010_13', 'Ngô Văn Sơn', 'SE2010', '13'),
    ('se2010_14', 'Ngô Văn Thành', 'SE2010', '14'),
    ('se2010_15', 'Ngô Văn Tuấn', 'SE2010', '15'),
    ('se2010_16', 'Ngô Văn Việt', 'SE2010', '16'),
    ('se2010_17', 'Dương Thị Thảo', 'SE2010', '17'),
    ('se2010_18', 'Dương Thị Trang', 'SE2010', '18'),
    ('se2010_19', 'Dương Thị Ánh', 'SE2010', '19'),
    ('se2010_20', 'Dương Thị Diễm', 'SE2010', '20'),
    ('se2010_21', 'Dương Thị Hiền', 'SE2010', '21'),
    ('se2010_22', 'Dương Thị Kim', 'SE2010', '22'),
    ('se2010_23', 'Dương Thị Ly', 'SE2010', '23'),
    ('se2010_24', 'Dương Thị Mỹ', 'SE2010', '24'),
    ('se2010_25', 'Dương Thị Oanh', 'SE2010', '25'),
    ('se2010_26', 'Dương Thị Quỳnh', 'SE2010', '26'),
    ('se2010_27', 'Dương Thị Thanh', 'SE2010', '27'),
    ('se2010_28', 'Dương Thị Trinh', 'SE2010', '28'),
    ('se2010_29', 'Dương Thị Hằng', 'SE2010', '29'),
    ('se2010_30', 'Dương Thị Huyền', 'SE2010', '30');

-- Reuse the demo name list, with distinct accounts and enrollment for each new class.
INSERT INTO
    demo_students (username, full_name, class_code, seat)
SELECT
    lower(new_class.code) || '_' || lpad(student.seat::text, 2, '0'),
    student.full_name,
    new_class.code,
    student.seat
FROM
    demo_students student
    CROSS JOIN (
        VALUES
            ('SE2060'),
            ('SE2061')
    ) new_class (code)
WHERE
    student.class_code = 'SE2059';

INSERT INTO
    users (
        username,
        email,
        password,
        full_name,
        role_id,
        status
    )
SELECT
    ds.username,
    ds.username || '@example.com',
    p.hash,
    ds.full_name,
    r.setting_id,
    'ACTIVE'
FROM
    demo_students ds
    CROSS JOIN demo_password p
    JOIN settings r ON r.type = 'ROLE'
    AND r.code = 'STUDENT';

INSERT INTO
    class_students (class_id, user_id, status, note)
SELECT
    c.class_id,
    u.user_id,
    'ACTIVE',
    'Demo student seat ' || ds.seat
FROM
    demo_students ds
    JOIN classes c ON c.class_code = ds.class_code
    JOIN users u ON u.username = ds.username;

INSERT INTO
    class_subjects (class_id, subject_id, teacher_id, status)
SELECT
    c.class_id,
    s.setting_id,
    u.user_id,
    'ACTIVE'
FROM
    classes c
    CROSS JOIN settings s
    JOIN users u ON u.username = CASE s.code
        WHEN 'SWP391' THEN 'teacher01'
        ELSE 'teacher02'
    END
WHERE
    s.type = 'SUBJECT'
    AND s.code IN ('SWP391', 'PRJ301');

WITH
    numbered AS (
        SELECT
            setting_id,
            row_number() OVER (
                ORDER BY
                    setting_id
            ) -1 AS n
        FROM
            settings
        WHERE
            type = 'SUBJECT'
            AND code NOT IN ('SWP391', 'PRJ301')
    )
INSERT INTO
    class_subjects (class_id, subject_id, teacher_id, status)
SELECT
    c.class_id,
    s.setting_id,
    u.user_id,
    'ACTIVE'
FROM
    classes c
    JOIN numbered s ON (c.class_id -1) % 7 = s.n % 7
    JOIN users u ON u.username = 'teacher' || lpad((3 + s.n % 6)::text, 2, '0')
WHERE
    c.class_code NOT IN ('SE2060', 'SE2061');

-- Give the new classes the same subjects and Teachers as SE2059, without repeating SWP391 / PRJ301.
INSERT INTO
    class_subjects (class_id, subject_id, teacher_id, status)
SELECT
    new_class.class_id,
    subject.subject_id,
    subject.teacher_id,
    subject.status
FROM
    classes original
    JOIN class_subjects subject ON subject.class_id = original.class_id
    CROSS JOIN classes new_class
WHERE
    original.class_code = 'SE2059'
    AND new_class.class_code IN ('SE2060', 'SE2061')
    AND NOT EXISTS (
        SELECT
            1
        FROM
            class_subjects existing
        WHERE
            existing.class_id = new_class.class_id
            AND existing.subject_id = subject.subject_id
    );

CREATE TEMP TABLE demo_template_stages (
    subject_code TEXT,
    stage INT,
    title TEXT,
    description TEXT,
    start_day INT,
    end_day INT
) ON
COMMIT
DROP;

INSERT INTO
    demo_template_stages (
        subject_code,
        stage,
        title,
        description,
        start_day,
        end_day
    )
VALUES
    (
        'SWP391',
        '1',
        'Phân tích yêu cầu và thiết kế hệ thống',
        'Chọn đề tài đã được giáo viên phê duyệt; phân tích yêu cầu, xây dựng SRS, use case, mô hình dữ liệu và bản thiết kế MVC/UI.',
        '10',
        '40'
    ),
    (
        'SWP391',
        '2',
        'Triển khai chức năng và kiểm thử',
        'Phát triển chức năng theo SRS, áp dụng MVC, Git và kiểm thử đơn vị/tích hợp; theo dõi tiến độ theo task.',
        '45',
        '100'
    ),
    (
        'SWP391',
        '3',
        'Hoàn thiện sản phẩm và bảo vệ',
        'Tích hợp sản phẩm, triển khai thử nghiệm, chuẩn bị tài liệu bàn giao, báo cáo kết quả và thuyết trình.',
        '80',
        '115'
    ),
    (
        'PRJ301',
        '1',
        'Servlet, JSP and MVC Foundations',
        'Build a Java web application using Servlet/Filter controllers, JSP views and request/session scopes.',
        '7',
        '30'
    ),
    (
        'PRJ301',
        '2',
        'Authentication and Database Integration',
        'Implement registration, sign-in, role-based authorization, sessions and database access with input validation.',
        '40',
        '90'
    ),
    (
        'PRJ301',
        '3',
        'Java Web Final Project',
        'Deliver a Java MVC web application with persistent data, test evidence, documentation and an introductory JPA exercise.',
        '80',
        '115'
    );

INSERT INTO
    assignment_templates (
        subject_id,
        template_name,
        description,
        rubric,
        status
    )
SELECT
    s.setting_id,
    st.title,
    st.description,
    '[{"criterionId": "C1", "criterionName": "Functionality", "maxPoints": 4}, {"criterionId": "C2", "criterionName": "Code quality", "maxPoints": 3}, {"criterionId": "C3", "criterionName": "Testing and documentation", "maxPoints": 3}]',
    'ACTIVE'
FROM
    demo_template_stages st
    JOIN settings s ON s.type = 'SUBJECT'
    AND s.code = st.subject_code;

INSERT INTO
    assignment_templates (
        subject_id,
        template_name,
        description,
        rubric,
        status
    )
SELECT
    setting_id,
    code || ' Practice Template',
    'Practice assignment for ' || name,
    '[{"criterionId": "C1", "criterionName": "Functionality", "maxPoints": 4}, {"criterionId": "C2", "criterionName": "Code quality", "maxPoints": 3}, {"criterionId": "C3", "criterionName": "Testing and documentation", "maxPoints": 3}]',
    'ACTIVE'
FROM
    settings
WHERE
    type = 'SUBJECT'
    AND code NOT IN ('SWP391', 'PRJ301');

INSERT INTO
    assignments (
        class_id,
        template_id,
        teacher_id,
        title,
        description,
        start_date,
        due_date,
        status,
        vote_enabled,
        vote_deadline
    )
SELECT
    c.class_id,
    t.template_id,
    cs.teacher_id,
    s.code || ' - ' || st.title,
    st.description,
    sem.start_date + st.start_day,
    LEAST(sem.start_date + st.end_day, sem.end_date -2) + TIME '23:59',
    CASE
        WHEN CURRENT_TIMESTAMP > LEAST(sem.start_date + st.end_day, sem.end_date -2) + TIME '23:59' THEN 'CLOSED'
        ELSE 'PUBLISHED'
    END,
    s.code = 'SWP391'
    AND st.stage = 3,
    sem.start_date + 75 + TIME '23:59'
FROM
    classes c
    JOIN settings sem ON sem.setting_id = c.semester_id
    JOIN class_subjects cs ON cs.class_id = c.class_id
    JOIN settings s ON s.setting_id = cs.subject_id
    JOIN demo_template_stages st ON st.subject_code = s.code
    JOIN assignment_templates t ON t.subject_id = s.setting_id
    AND t.template_name = st.title;

-- Keep one ongoing assignment per demo class during November 1 - December 20, 2026.
-- Earlier stages finish before November; final projects start after this demo window.
WITH
    demo_schedule AS (
        SELECT
            a.assignment_id,
            CASE
                WHEN s.code = 'SWP391'
                AND st.stage = 2 THEN TIMESTAMP '2026-11-01 00:00:00'
                WHEN st.stage = 3 THEN TIMESTAMP '2026-12-21 00:00:00'
                ELSE a.start_date
            END AS starts,
            CASE
                WHEN s.code = 'SWP391'
                AND st.stage = 2 THEN TIMESTAMP '2026-12-20 23:59:59'
                WHEN st.stage = 3 THEN TIMESTAMP '2026-12-29 23:59:59'
                ELSE LEAST(a.due_date, TIMESTAMP '2026-10-31 23:59:59')
            END AS ends,
            CASE
                WHEN a.vote_enabled THEN TIMESTAMP '2026-12-26 23:59:59'
                ELSE a.vote_deadline
            END AS vote_ends
        FROM
            assignments a
            JOIN classes c USING (class_id)
            JOIN assignment_templates t ON t.template_id = a.template_id
            JOIN settings s ON s.setting_id = t.subject_id
            JOIN demo_template_stages st ON st.subject_code = s.code
            AND st.title = t.template_name
        WHERE
            c.class_code IN ('SE2059', 'SE2060', 'SE2061')
    )
UPDATE assignments a
SET
    start_date = demo.starts,
    due_date = demo.ends,
    status = CASE
        WHEN CURRENT_TIMESTAMP > demo.ends THEN 'CLOSED'
        ELSE 'PUBLISHED'
    END,
    vote_deadline = demo.vote_ends
FROM
    demo_schedule demo
WHERE
    demo.assignment_id = a.assignment_id;

-- Separate groups per SWP391 assignment. Six groups of five students each.
CREATE TEMP TABLE demo_groups ON
COMMIT
DROP AS
SELECT
    a.assignment_id,
    a.class_id,
    n AS group_no,
    a.status
FROM
    assignments a
    JOIN assignment_templates t ON t.template_id = a.template_id
    JOIN settings s ON s.setting_id = t.subject_id
    CROSS JOIN generate_series(1, 6) n
WHERE
    s.code = 'SWP391';

INSERT INTO
    groups (class_id, group_name, description, status)
SELECT
    class_id,
    'Group ' || group_no,
    'Demo assignment #' || assignment_id,
    CASE
        WHEN status = 'CLOSED' THEN 'COMPLETED'
        ELSE 'ACTIVE'
    END
FROM
    demo_groups
ORDER BY
    assignment_id,
    group_no;

INSERT INTO
    group_students (group_id, user_id, status)
SELECT
    g.group_id,
    u.user_id,
    'ACTIVE'
FROM
    demo_groups dg
    JOIN groups g ON g.class_id = dg.class_id
    AND g.group_name = 'Group ' || dg.group_no
    AND g.description = 'Demo assignment #' || dg.assignment_id
    JOIN classes c ON c.class_id = g.class_id
    JOIN demo_students ds ON ds.class_code = c.class_code
    AND (ds.seat -1) / 5 + 1 = dg.group_no
    JOIN users u ON u.username = ds.username;

INSERT INTO
    assignment_scopes (
        assignment_id,
        scope_type,
        group_id,
        status,
        closed_at
    )
SELECT
    dg.assignment_id,
    'GROUP',
    g.group_id,
    CASE
        WHEN a.status = 'CLOSED' THEN 'CLOSED'
        ELSE 'ACTIVE'
    END,
    CASE
        WHEN a.status = 'CLOSED' THEN a.due_date
    END
FROM
    demo_groups dg
    JOIN assignments a ON a.assignment_id = dg.assignment_id
    JOIN groups g ON g.class_id = dg.class_id
    AND g.group_name = 'Group ' || dg.group_no
    AND g.description = 'Demo assignment #' || dg.assignment_id;

INSERT INTO
    assignment_scopes (
        assignment_id,
        scope_type,
        student_id,
        status,
        closed_at
    )
SELECT
    a.assignment_id,
    'INDIVIDUAL',
    cs.user_id,
    CASE
        WHEN a.status = 'CLOSED' THEN 'CLOSED'
        ELSE 'ACTIVE'
    END,
    CASE
        WHEN a.status = 'CLOSED' THEN a.due_date
    END
FROM
    assignments a
    JOIN assignment_templates t ON t.template_id = a.template_id
    JOIN settings s ON s.setting_id = t.subject_id
    AND s.code = 'PRJ301'
    JOIN class_students cs ON cs.class_id = a.class_id;

CREATE TEMP TABLE demo_guidance (
    subject_code TEXT,
    position INT,
    title TEXT,
    objectives TEXT,
    refs TEXT,
    task_name TEXT
) ON
COMMIT
DROP;

INSERT INTO
    demo_guidance (
        subject_code,
        position,
        title,
        objectives,
        refs,
        task_name
    )
VALUES
    (
        'SWP391',
        '1',
        'CLO1',
        'Analyze and clarify project requirements with AI-assisted elicitation and documentation',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'SWP391',
        '2',
        'CLO2',
        'Design system modules and databases using MVC, OOP, and AI-supported modelling tools',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'SWP391',
        '3',
        'CLO3',
        'Create ERD models and implement relational databases with SQL, applying AI tools for design validation and query optimization.',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'SWP391',
        '4',
        'CLO4',
        'Develop web applications in Java/.NET/Node.js with AI-enhanced coding, debugging, and workflow implementation.',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'SWP391',
        '5',
        'CLO5',
        'Demonstrate teamwork, professional ethics, and responsible AI use in software development.',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'SWP391',
        '6',
        'CLO6',
        'Deliver effective presentations and reports with AI-aided content and visualization.',
        'SWP391 course materials; instructor guidance.',
        ''
    ),
    (
        'PRJ301',
        '1',
        'Java Web Concepts and MVC',
        'Understand Servlet/JSP, request/session/application/page scopes and Servlet/Filter controllers.',
        'Java Servlet and JSP course materials; Tomcat documentation.',
        'Explain the request-response flow and implement an MVC feature'
    ),
    (
        'PRJ301',
        '2',
        'Persistence and Authentication',
        'Build persistent CRUD, validate inputs, use prepared statements, protect routes and manage sessions.',
        'Java JDBC/JPA course materials; PostgreSQL.',
        'Implement and validate persistent data and authentication'
    ),
    (
        'PRJ301',
        '3',
        'Testing and Delivery',
        'Verify normal and invalid inputs, demonstrate authorization and prepare a working Java web application.',
        'JUnit; Tomcat deployment notes.',
        'Test the feature and prepare deployment instructions'
    );

CREATE TEMP TABLE demo_task_definitions (
    subject_code TEXT,
    position INT,
    task_name TEXT,
    instructions TEXT
) ON
COMMIT
DROP;

INSERT INTO
    demo_task_definitions (subject_code, position, task_name, instructions)
VALUES
    (
        'SWP391',
        '1',
        'Join the team as arranged by the teacher',
        'Join the team as arranged by the teacher'
    ),
    (
        'SWP391',
        '2',
        'Select the project topic & technology stack and get approval from teacher before implementing',
        'Select the project topic & technology stack and get approval from teacher before implementing'
    ),
    (
        'SWP391',
        '3',
        'Attend at least 80% of contact slots in order to be accepted to the final presentation.',
        'Attend at least 80% of contact slots in order to be accepted to the final presentation.'
    ),
    (
        'SWP391',
        '4',
        'Analyze requirements, write user requirements, and create system diagrams with AI-assisted tools.',
        'Analyze requirements, write user requirements, and create system diagrams with AI-assisted tools.'
    ),
    (
        'SWP391',
        '5',
        'Design system architecture, database schema, and UI/UX wireframes using MVC, OOP, and AI suggestions.',
        'Design system architecture, database schema, and UI/UX wireframes using MVC, OOP, and AI suggestions.'
    ),
    (
        'SWP391',
        '6',
        'Implement core features with AI-supported coding, apply coding standards, and manage source code in Git.',
        'Implement core features with AI-supported coding, apply coding standards, and manage source code in Git.'
    ),
    (
        'SWP391',
        '7',
        'Develop and run unit/integration tests, using AI to suggest and refine test cases.',
        'Develop and run unit/integration tests, using AI to suggest and refine test cases.'
    ),
    (
        'SWP391',
        '8',
        'Deploy the application to staging, verify functionality, and prepare for final delivery.',
        'Deploy the application to staging, verify functionality, and prepare for final delivery.'
    ),
    (
        'SWP391',
        '9',
        'Manage project progress, present milestones, and prepare high-quality reports with AI support.',
        'Manage project progress, present milestones, and prepare high-quality reports with AI support.'
    ),
    (
        'PRJ301',
        '1',
        'Explain the request-response flow and implement an MVC feature',
        'Understand Servlet/JSP, request/session/application/page scopes and Servlet/Filter controllers.'
    ),
    (
        'PRJ301',
        '2',
        'Implement and validate persistent data and authentication',
        'Build persistent CRUD, validate inputs, use prepared statements, protect routes and manage sessions.'
    ),
    (
        'PRJ301',
        '3',
        'Test the feature and prepare deployment instructions',
        'Verify normal and invalid inputs, demonstrate authorization and prepare a working Java web application.'
    );

INSERT INTO
    assignment_scopes (
        assignment_id,
        scope_type,
        scope_title,
        learning_objectives,
        reference_materials,
        assessment_criteria,
        status,
        closed_at
    )
SELECT
    a.assignment_id,
    'CLASS',
    gd.title,
    gd.objectives,
    gd.refs,
    t.rubric,
    CASE
        WHEN a.status = 'CLOSED' THEN 'CLOSED'
        ELSE 'ACTIVE'
    END,
    CASE
        WHEN a.status = 'CLOSED' THEN a.due_date
    END
FROM
    assignments a
    JOIN assignment_templates t ON t.template_id = a.template_id
    JOIN settings s ON s.setting_id = t.subject_id
    JOIN demo_guidance gd ON gd.subject_code = s.code;

-- Scopes and tasks independently belong to the assignment.
-- A shared task is stored once, not copied for each student. Student views are read-only.
INSERT INTO
    tasks (
        assignment_id,
        assigner_id,
        assignee_id,
        task_name,
        description,
        status,
        display_order
    )
SELECT
    a.assignment_id,
    a.teacher_id,
    NULL,
    gd.task_name,
    gd.instructions,
    'PENDING',
    gd.position
FROM
    assignments a
    JOIN assignment_templates t ON t.template_id = a.template_id
    JOIN settings s ON s.setting_id = t.subject_id
    JOIN demo_task_definitions gd ON gd.subject_code = s.code;

-- Submission attempts belong to ASSIGNMENTS, never to individual tasks.
INSERT INTO
    submissions (
        assignment_id,
        submitter_id,
        group_id,
        student_id,
        submission_link,
        submitted_at,
        status
    )
SELECT
    sc.assignment_id,
    COALESCE(
        sc.student_id,
        (
            SELECT
                min(gs.user_id)
            FROM
                group_students gs
            WHERE
                gs.group_id = sc.group_id
        )
    ),
    sc.group_id,
    sc.student_id,
    'https://example.com/ams/demo/' || sc.assignment_id || '/' || COALESCE(sc.group_id, sc.student_id) || '/attempt-' || attempt,
    a.start_date + INTERVAL '10 days' + attempt * INTERVAL '2 hours',
    'SUBMITTED'
FROM
    assignment_scopes sc
    JOIN assignments a ON a.assignment_id = sc.assignment_id
    CROSS JOIN generate_series(1, 2) attempt
WHERE
    sc.scope_type IN ('GROUP', 'INDIVIDUAL')
    AND a.start_date + INTERVAL '10 days' + attempt * INTERVAL '2 hours' < LEAST(a.due_date, CURRENT_TIMESTAMP);

UPDATE submissions sub
SET
    teacher_id = a.teacher_id,
    status = 'GRADED',
    score = 8.50,
    result = 'PASSED',
    feedback = 'Good work. Improve test coverage and documentation.',
    evaluated_at = a.due_date + INTERVAL '1 hour',
    criteria_scores = '[{"criterionId":"C1","criterionName":"Functionality","maxPoints":4,"score":3.5,"comment":"Meets core requirements"},{"criterionId":"C2","criterionName":"Code quality","maxPoints":3,"score":2.5,"comment":"Readable implementation"},{"criterionId":"C3","criterionName":"Testing and documentation","maxPoints":3,"score":2.5,"comment":"Add edge cases"}]'
FROM
    assignments a
WHERE
    a.assignment_id = sub.assignment_id
    AND a.status = 'CLOSED'
    AND CURRENT_TIMESTAMP > a.due_date + INTERVAL '1 hour'
    AND NOT EXISTS (
        SELECT
            1
        FROM
            submissions newer
        WHERE
            newer.assignment_id = sub.assignment_id
            AND newer.group_id IS NOT DISTINCT FROM sub.group_id
            AND newer.student_id IS NOT DISTINCT FROM sub.student_id
            AND newer.submitted_at > sub.submitted_at
    );

INSERT INTO
    assignment_votes (class_id, assignment_id, student_id, voted_at)
SELECT
    a.class_id,
    a.assignment_id,
    cs.user_id,
    LEAST(
        a.vote_deadline - INTERVAL '1 day',
        CURRENT_TIMESTAMP - INTERVAL '1 hour'
    )
FROM
    assignments a
    JOIN class_students cs ON cs.class_id = a.class_id
    JOIN demo_students ds ON ds.username = (
        SELECT
            username
        FROM
            users
        WHERE
            user_id = cs.user_id
    )
WHERE
    a.vote_enabled
    AND ds.seat <= 12
    AND CURRENT_TIMESTAMP > a.start_date
    AND a.vote_deadline > a.start_date;

INSERT INTO
    verification_codes (user_id, code, purpose, expires_at, is_used)
SELECT
    user_id,
    '123456',
    'SIGNUP',
    CURRENT_TIMESTAMP - INTERVAL '1 day',
    TRUE
FROM
    users
WHERE
    username = 'student01';

INSERT INTO
    audit_logs (user_id, action, target_entity, target_id, detail)
SELECT
    user_id,
    'LOGIN',
    'USER',
    user_id,
    'Demo account ready for review'
FROM
    users
WHERE
    username IN (
        'admin',
        'expert1',
        'expert2',
        'teacher01',
        'teacher02'
    );

-- Fail the entire seed transaction if the intended fixture shape is not satisfied.
DO $$ BEGIN
 IF (SELECT count(*) FROM classes)<>23 THEN RAISE EXCEPTION 'Expected 23 classes'; END IF;
 IF (SELECT count(*) FROM users u JOIN settings role ON role.setting_id=u.role_id WHERE role.type='ROLE' AND role.code='STUDENT')<>690
 THEN RAISE EXCEPTION 'Expected 690 students'; END IF;
 IF (SELECT count(*) FROM settings WHERE type='SUBJECT')<>30 THEN RAISE EXCEPTION 'Expected 30 subjects'; END IF;
 IF EXISTS (SELECT class_id FROM classes c LEFT JOIN class_students cs USING(class_id) GROUP BY class_id HAVING count(cs.user_id)<>30)
 THEN RAISE EXCEPTION 'Every class must have exactly 30 students'; END IF;
 IF EXISTS (SELECT c.class_id FROM classes c LEFT JOIN assignments a USING(class_id)
            WHERE c.class_code IN ('SE2059','SE2060','SE2061') GROUP BY c.class_id HAVING count(a.assignment_id)<>6)
 THEN RAISE EXCEPTION 'SE2059, SE2060 and SE2061 must each have six SWP391 / PRJ301 assignments'; END IF;
 IF EXISTS (SELECT c.class_id FROM classes c LEFT JOIN assignments a ON a.class_id=c.class_id
             AND a.start_date<=TIMESTAMP '2026-12-20 23:59:59' AND a.due_date>=TIMESTAMP '2026-11-01 00:00:00'
            WHERE c.class_code IN ('SE2059','SE2060','SE2061') GROUP BY c.class_id HAVING count(a.assignment_id)<>1)
 THEN RAISE EXCEPTION 'Each demo class must have exactly one assignment during November 1 - December 20, 2026'; END IF;
 IF EXISTS (SELECT 1 FROM groups g LEFT JOIN group_students gs USING(group_id) GROUP BY g.group_id HAVING count(gs.user_id)<>5)
 THEN RAISE EXCEPTION 'Every assignment group must have five students'; END IF;
 IF EXISTS (
   SELECT 1 FROM assignments a JOIN assignment_templates t USING(template_id)
   JOIN settings subject ON subject.setting_id=t.subject_id AND subject.code='SWP391'
   WHERE (SELECT count(*) FROM assignment_scopes sc WHERE sc.assignment_id=a.assignment_id AND sc.scope_type='CLASS')<>6
 ) THEN RAISE EXCEPTION 'Each SWP391 assignment must contain six shared CLO scopes'; END IF;
 IF EXISTS (
   SELECT 1 FROM assignments a JOIN assignment_templates template USING(template_id)
   JOIN settings subject ON subject.setting_id=template.subject_id AND subject.code='SWP391'
   WHERE (SELECT count(*) FROM tasks t WHERE t.assignment_id=a.assignment_id AND t.assignee_id IS NULL)<>9
 ) THEN RAISE EXCEPTION 'Each SWP391 assignment must contain nine class-wide tasks'; END IF;
 IF EXISTS (
   SELECT 1 FROM assignments a JOIN assignment_templates template USING(template_id)
   JOIN settings subject ON subject.setting_id=template.subject_id AND subject.code='PRJ301'
   WHERE (SELECT count(*) FROM tasks t WHERE t.assignment_id=a.assignment_id AND t.assignee_id IS NULL)<>3
 ) THEN RAISE EXCEPTION 'Each PRJ301 assignment must contain three class-wide tasks'; END IF;
 IF EXISTS (SELECT 1 FROM tasks WHERE assignee_id IS NOT NULL)
 THEN RAISE EXCEPTION 'Demo tasks must be shared with the whole class'; END IF;
 IF EXISTS (SELECT assignment_id,display_order FROM tasks GROUP BY assignment_id,display_order HAVING count(*)>1)
 THEN RAISE EXCEPTION 'Shared demo tasks must not be duplicated for individual students'; END IF;
END $$;

COMMIT;

-- Read-only summary after successful import.
SELECT
    c.class_code,
    sem.name AS semester,
    c.status,
    count(cs.user_id) AS students
FROM
    classes c
    JOIN settings sem ON sem.setting_id = c.semester_id
    LEFT JOIN class_students cs USING (class_id)
GROUP BY
    c.class_id,
    sem.name
ORDER BY
    c.class_code;
