-- AMS final schema for a fresh PostgreSQL database.
-- 16 original tables plus assignment_votes. Subjects are stored in settings.
-- Run insertf.sql after this file. No separate migrations are needed.
BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =============================================================================
-- SECTION 1: POLYMORPHIC SETTINGS (ROLE / SEMESTER / SUBJECT)
-- =============================================================================
CREATE TABLE IF NOT EXISTS settings (
    setting_id SERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL CHECK (type IN ('ROLE', 'SEMESTER', 'SUBJECT')),
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    -- SEMESTER-only columns
    start_date DATE, -- populated only when type = 'SEMESTER'
    end_date DATE, -- populated only when type = 'SEMESTER'
    -- SUBJECT-only columns
    category VARCHAR(50), -- populated only when type = 'SUBJECT'
    level VARCHAR(50), -- populated only when type = 'SUBJECT'
    credit INT, -- populated only when type = 'SUBJECT'
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_settings_type_code UNIQUE (type, code),
    -- end_date must be >= start_date when both are present
    CONSTRAINT chk_settings_date_order CHECK (
        end_date IS NULL
        OR start_date IS NULL
        OR end_date >= start_date
    ),
    -- SEMESTER rows MUST have both start_date and end_date
    CONSTRAINT chk_settings_semester_dates CHECK (
        type <> 'SEMESTER'
        OR (
            start_date IS NOT NULL
            AND end_date IS NOT NULL
        )
    ),
    -- Only SEMESTER rows may have start_date / end_date
    CONSTRAINT chk_settings_non_semester_no_dates CHECK (
        type = 'SEMESTER'
        OR (
            start_date IS NULL
            AND end_date IS NULL
        )
    ),
    -- Only SUBJECT rows may have category / level / credit
    CONSTRAINT chk_settings_non_subject_no_subject_cols CHECK (
        type = 'SUBJECT'
        OR (
            category IS NULL
            AND level IS NULL
            AND credit IS NULL
        )
    )
);

-- =============================================================================
-- SECTION 2: USERS
-- =============================================================================
CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    role_id INT NOT NULL REFERENCES settings (setting_id), -- type = 'ROLE'
    username VARCHAR(50) NOT NULL UNIQUE,
    google_subject VARCHAR(255),
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255), -- NULL for Google-authenticated accounts
    full_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (
        status IN ('PENDING', 'ACTIVE', 'LOCKED', 'INACTIVE')
    ),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 3: SUBJECT EXPERTS  (N-N: settings[SUBJECT] ↔ users)
-- =============================================================================
CREATE TABLE IF NOT EXISTS subject_experts (
    subject_id INT NOT NULL REFERENCES settings (setting_id), -- type = 'SUBJECT'
    user_id INT NOT NULL REFERENCES users (user_id),
    acceptance_status VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED',
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    PRIMARY KEY (subject_id, user_id),
    CONSTRAINT chk_subject_experts_acceptance_status CHECK (
        acceptance_status IN ('PENDING', 'ACCEPTED', 'DECLINED')
    )
);

-- =============================================================================
-- SECTION 4: CLASSES
-- =============================================================================
CREATE TABLE IF NOT EXISTS classes (
    class_id SERIAL PRIMARY KEY,
    semester_id INT NOT NULL REFERENCES settings (setting_id), -- type = 'SEMESTER'
    class_code VARCHAR(30) NOT NULL UNIQUE,
    class_name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 5: CLASS_SUBJECTS  (N-N: classes ↔ settings[SUBJECT] with assigned teacher)
-- =============================================================================
CREATE TABLE IF NOT EXISTS class_subjects (
    class_id INT NOT NULL REFERENCES classes (class_id) ON DELETE CASCADE,
    subject_id INT NOT NULL REFERENCES settings (setting_id), -- type = 'SUBJECT'
    teacher_id INT NOT NULL REFERENCES users (user_id), -- Lecturer assigned to this subject for this class
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (class_id, subject_id)
);

-- =============================================================================
-- SECTION 6: CLASS_STUDENTS  (N-N: classes ↔ users)
-- =============================================================================
CREATE TABLE IF NOT EXISTS class_students (
    class_id INT NOT NULL REFERENCES classes (class_id) ON DELETE CASCADE,
    user_id INT NOT NULL REFERENCES users (user_id), -- intentionally user_id, not student_id
    status VARCHAR(20) NOT NULL,
    note VARCHAR(5000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (class_id, user_id)
);

-- =============================================================================
-- SECTION 7: GROUPS
-- =============================================================================
CREATE TABLE IF NOT EXISTS groups (
    group_id SERIAL PRIMARY KEY,
    class_id INT NOT NULL REFERENCES classes (class_id) ON DELETE CASCADE,
    group_name VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 8: GROUP_STUDENTS  (N-N: groups ↔ users)
-- =============================================================================
CREATE TABLE IF NOT EXISTS group_students (
    group_id INT NOT NULL REFERENCES groups (group_id) ON DELETE CASCADE,
    user_id INT NOT NULL REFERENCES users (user_id),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id, user_id)
);

-- =============================================================================
-- SECTION 9: ASSIGNMENT TEMPLATES
-- =============================================================================
CREATE TABLE IF NOT EXISTS assignment_templates (
    template_id SERIAL PRIMARY KEY,
    subject_id INT NOT NULL REFERENCES settings (setting_id), -- type = 'SUBJECT'
    template_name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    rubric VARCHAR(5000),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 10: ASSIGNMENTS
-- =============================================================================
CREATE TABLE IF NOT EXISTS assignments (
    assignment_id SERIAL PRIMARY KEY,
    class_id INT NOT NULL REFERENCES classes (class_id),
    template_id INT NOT NULL REFERENCES assignment_templates (template_id),
    teacher_id INT NOT NULL REFERENCES users (user_id), -- kept for findByTeacher() / permission checks
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    start_date TIMESTAMP NOT NULL,
    due_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    vote_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    vote_deadline TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_assignments_due_after_start CHECK (due_date >= start_date)
);

-- UC19 Assignment Vote: mỗi sinh viên 1 phiếu / lớp, đổi vote = cập nhật dòng
CREATE TABLE IF NOT EXISTS assignment_votes (
    vote_id SERIAL PRIMARY KEY,
    class_id INT NOT NULL REFERENCES classes (class_id) ON DELETE CASCADE,
    assignment_id INT NOT NULL REFERENCES assignments (assignment_id) ON DELETE CASCADE,
    student_id INT NOT NULL REFERENCES users (user_id),
    voted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_assignment_votes_class_student UNIQUE (class_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_assignment_votes_assignment ON assignment_votes (assignment_id);

-- =============================================================================
-- SECTION 11: ASSIGNMENT_SCOPES (CLASS guidance; GROUP/INDIVIDUAL delivery)
-- =============================================================================
CREATE TABLE IF NOT EXISTS assignment_scopes (
    scope_id SERIAL PRIMARY KEY,
    scope_title VARCHAR(200),
    learning_objectives VARCHAR(2000),
    reference_materials VARCHAR(4000),
    assessment_criteria VARCHAR(5000),
    assignment_id INT NOT NULL REFERENCES assignments (assignment_id) ON DELETE CASCADE,
    scope_type VARCHAR(20) NOT NULL CHECK (scope_type IN ('GROUP', 'INDIVIDUAL', 'CLASS')),
    -- Populated when scope_type = 'GROUP'
    group_id INT REFERENCES groups (group_id),
    -- Populated when scope_type = 'INDIVIDUAL'
    student_id INT REFERENCES users (user_id),
    status VARCHAR(20) NOT NULL CONSTRAINT chk_assignment_scopes_status CHECK (
        UPPER(status) IN (
            'DEFINED',
            'ACTIVE',
            'INACTIVE',
            'CLOSED',
            'COMPLETED'
        )
    ),
    closed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- When GROUP, group_id must be set; when INDIVIDUAL, student_id must be set
    CONSTRAINT chk_scopes_group_has_group_id CHECK (
        scope_type <> 'GROUP'
        OR group_id IS NOT NULL
    ),
    CONSTRAINT chk_scopes_individual_has_student_id CHECK (
        scope_type <> 'INDIVIDUAL'
        OR student_id IS NOT NULL
    ),
    -- CLASS guidance has no private target; delivery rows have exactly one target.
    CONSTRAINT chk_scopes_exclusive_target CHECK (
        (
            scope_type = 'CLASS'
            AND group_id IS NULL
            AND student_id IS NULL
        )
        OR (
            scope_type = 'GROUP'
            AND group_id IS NOT NULL
            AND student_id IS NULL
        )
        OR (
            scope_type = 'INDIVIDUAL'
            AND student_id IS NOT NULL
            AND group_id IS NULL
        )
    )
);

-- =============================================================================
-- SECTION 12: TASKS
-- Tasks belong directly to assignments; learning scopes are independent guidance.
-- =============================================================================
CREATE TABLE IF NOT EXISTS tasks (
    task_id SERIAL PRIMARY KEY,
    assignment_id INT NOT NULL REFERENCES assignments (assignment_id) ON DELETE CASCADE,
    assigner_id INT NOT NULL REFERENCES users (user_id), -- who assigned the task
    assignee_id INT REFERENCES users (user_id), -- NULL means shared by all enrolled students
    task_name VARCHAR(200) NOT NULL CONSTRAINT chk_tasks_name_not_blank CHECK (length(btrim(task_name)) BETWEEN 1 AND 200),
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL CONSTRAINT chk_tasks_status CHECK (
        UPPER(status) IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')
    ),
    display_order INT,
    completed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 13: TIME_LOGS
-- =============================================================================
CREATE TABLE IF NOT EXISTS time_logs (
    time_log_id SERIAL PRIMARY KEY,
    task_id INT NOT NULL REFERENCES tasks (task_id) ON DELETE CASCADE,
    student_id INT NOT NULL REFERENCES users (user_id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    total_hours NUMERIC(6, 2),
    description VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    work_date DATE GENERATED ALWAYS AS (start_time::date) STORED,
    CONSTRAINT chk_time_logs_end_after_start CHECK (
        end_time IS NULL
        OR end_time > start_time
    ),
    CONSTRAINT chk_time_logs_total_hours_non_negative CHECK (
        total_hours IS NULL
        OR total_hours >= 0
    )
);

-- =============================================================================
-- SECTION 14: SUBMISSIONS
-- =============================================================================
CREATE TABLE IF NOT EXISTS submissions (
    submission_id SERIAL PRIMARY KEY,
    assignment_id INT NOT NULL REFERENCES assignments (assignment_id),
    submitter_id INT NOT NULL REFERENCES users (user_id), -- person who clicked submit
    -- For group submissions (scope_type = 'GROUP')
    group_id INT REFERENCES groups (group_id),
    -- For individual submissions (scope_type = 'INDIVIDUAL')
    student_id INT REFERENCES users (user_id),
    -- Grader (NULL until graded)
    teacher_id INT REFERENCES users (user_id),
    file_url VARCHAR(500),
    submission_link VARCHAR(500),
    submitted_at TIMESTAMP,
    status VARCHAR(20) NOT NULL,
    score NUMERIC(4, 2),
    feedback VARCHAR(2000),
    result VARCHAR(20) CHECK (result IN ('PASSED', 'FAILED')),
    criteria_scores TEXT, -- JSON breakdown of criteria scores: [{"criterionId":"C1","criterionName":"...","maxPoints":4.0,"score":3.5,"comment":"..."}]
    evaluated_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_submissions_score_non_negative CHECK (
        score IS NULL
        OR score >= 0
    ),
    -- Exactly one of group_id / student_id is NOT NULL (exclusive)
    CONSTRAINT chk_submissions_exclusive_target CHECK (
        (
            group_id IS NOT NULL
            AND student_id IS NULL
        )
        OR (
            student_id IS NOT NULL
            AND group_id IS NULL
        )
    )
);

-- =============================================================================
-- SECTION 15: VERIFICATION CODES
-- =============================================================================
CREATE TABLE IF NOT EXISTS verification_codes (
    verification_code_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    code VARCHAR(20) NOT NULL,
    purpose VARCHAR(50) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 16: AUDIT LOGS
-- =============================================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    audit_log_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users (user_id), -- NULL for system-generated actions
    action VARCHAR(50) NOT NULL,
    target_entity VARCHAR(50),
    target_id INT, -- polymorphic reference — intentionally NOT a FK
    detail VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- SECTION 17: INDEXES
-- =============================================================================
-- All indexes use IF NOT EXISTS for idempotent re-runs.
-- Named with pattern: idx_<table>_<column(s)>
-- users
CREATE INDEX IF NOT EXISTS idx_users_role_id ON users (role_id);

CREATE UNIQUE INDEX IF NOT EXISTS uq_users_google_subject ON users (google_subject);

-- subject_experts
CREATE INDEX IF NOT EXISTS idx_subject_experts_user_id ON subject_experts (user_id);

-- classes
CREATE INDEX IF NOT EXISTS idx_classes_semester_id ON classes (semester_id);

-- class_students
CREATE INDEX IF NOT EXISTS idx_class_students_user_id ON class_students (user_id);

-- class_subjects
CREATE INDEX IF NOT EXISTS idx_class_subjects_subject_id ON class_subjects (subject_id);

CREATE INDEX IF NOT EXISTS idx_class_subjects_teacher_id ON class_subjects (teacher_id);

-- groups
CREATE INDEX IF NOT EXISTS idx_groups_class_id ON groups (class_id);

-- group_students
CREATE INDEX IF NOT EXISTS idx_group_students_user_id ON group_students (user_id);

-- assignment_templates
CREATE INDEX IF NOT EXISTS idx_assignment_templates_subject_id ON assignment_templates (subject_id);

-- assignments
CREATE INDEX IF NOT EXISTS idx_assignments_class_id ON assignments (class_id);

CREATE INDEX IF NOT EXISTS idx_assignments_template_id ON assignments (template_id);

CREATE INDEX IF NOT EXISTS idx_assignments_teacher_id ON assignments (teacher_id);

-- assignment_scopes
CREATE INDEX IF NOT EXISTS idx_assignment_scopes_assignment_id ON assignment_scopes (assignment_id);

CREATE INDEX IF NOT EXISTS idx_assignment_scopes_group_id ON assignment_scopes (group_id);

CREATE INDEX IF NOT EXISTS idx_assignment_scopes_student_id ON assignment_scopes (student_id);

-- A group belongs to only one assignment; group names may repeat in another assignment.
CREATE UNIQUE INDEX IF NOT EXISTS uq_assignment_scopes_one_assignment_per_group ON assignment_scopes (group_id)
WHERE
    group_id IS NOT NULL;

-- tasks
CREATE INDEX IF NOT EXISTS idx_tasks_assignment_id ON tasks (assignment_id);

CREATE INDEX IF NOT EXISTS idx_tasks_assigner_id ON tasks (assigner_id);

CREATE INDEX IF NOT EXISTS idx_tasks_assignee_id ON tasks (assignee_id);

-- time_logs
CREATE INDEX IF NOT EXISTS idx_time_logs_task_id ON time_logs (task_id);

CREATE INDEX IF NOT EXISTS idx_time_logs_student_id ON time_logs (student_id);

-- submissions
CREATE INDEX IF NOT EXISTS idx_submissions_assignment_id ON submissions (assignment_id);

CREATE INDEX IF NOT EXISTS idx_submissions_group_id ON submissions (group_id);

CREATE INDEX IF NOT EXISTS idx_submissions_student_id ON submissions (student_id);

CREATE INDEX IF NOT EXISTS idx_submissions_submitter_id ON submissions (submitter_id);

CREATE INDEX IF NOT EXISTS idx_submissions_teacher_id ON submissions (teacher_id);

-- verification_codes
CREATE INDEX IF NOT EXISTS idx_verification_codes_user_id ON verification_codes (user_id);

-- audit_logs
CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id ON audit_logs (user_id);

-- Student workflow indexes
CREATE INDEX IF NOT EXISTS idx_tasks_assignee_status ON tasks (assignee_id, status);

CREATE INDEX IF NOT EXISTS idx_time_logs_student_work_date ON time_logs (student_id, work_date DESC);

COMMIT;
