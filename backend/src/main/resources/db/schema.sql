-- HR Communication: database schema (MySQL 8)
-- Runs automatically when the backend starts. Safe to run more than once.

CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(30)  NOT NULL,
    description VARCHAR(200) NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_roles_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS departments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_departments_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(20)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    designation   VARCHAR(100) NOT NULL,
    joining_date  DATE         NOT NULL,
    role_id       BIGINT       NOT NULL,
    department_id BIGINT       NOT NULL,
    manager_id    BIGINT       NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    -- Increased when the password changes, which cancels tokens issued earlier.
    token_version INT          NOT NULL DEFAULT 0,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_users_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_users_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT fk_users_manager FOREIGN KEY (manager_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS holidays (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(120) NOT NULL,
    holiday_date DATE         NOT NULL,
    type         VARCHAR(20)  NOT NULL,
    description  VARCHAR(500) NULL,
    published    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_holidays_date_name UNIQUE (holiday_date, name),
    CONSTRAINT ck_holidays_type CHECK (type IN ('PUBLIC', 'OPTIONAL'))
);

CREATE TABLE IF NOT EXISTS events (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150)  NOT NULL,
    description VARCHAR(2000) NOT NULL,
    venue       VARCHAR(150)  NOT NULL,
    start_at    DATETIME(6)   NOT NULL,
    end_at      DATETIME(6)   NOT NULL,
    created_by  BIGINT        NOT NULL,
    created_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_events_end_at (end_at),
    CONSTRAINT ck_events_dates CHECK (end_at > start_at),
    CONSTRAINT fk_events_created_by FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS announcements (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(150)  NOT NULL,
    content    VARCHAR(4000) NOT NULL,
    start_date DATE          NOT NULL,
    end_date   DATE          NOT NULL,
    -- TRUE once employees were told about it (scheduled items wait for start_date).
    notified   BOOLEAN       NOT NULL DEFAULT FALSE,
    created_by BIGINT        NOT NULL,
    created_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_announcements_dates (start_date, end_date),
    CONSTRAINT ck_announcements_dates CHECK (end_date >= start_date),
    CONSTRAINT fk_announcements_created_by FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS daily_thoughts (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    content      VARCHAR(500) NOT NULL,
    author       VARCHAR(100) NULL,
    thought_date DATE         NOT NULL,
    created_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_daily_thoughts_date UNIQUE (thought_date)
);

CREATE TABLE IF NOT EXISTS resignations (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id      BIGINT        NOT NULL,
    reason           VARCHAR(2000) NOT NULL,
    resignation_date DATE          NOT NULL,
    last_working_day DATE          NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_resignations_status (status),
    CONSTRAINT ck_resignations_status CHECK (status IN ('PENDING_MANAGER', 'PENDING_HR', 'APPROVED', 'REJECTED')),
    CONSTRAINT ck_resignations_dates CHECK (last_working_day > resignation_date),
    CONSTRAINT fk_resignations_employee FOREIGN KEY (employee_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS approval_history (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    resignation_id BIGINT        NOT NULL,
    approver_id    BIGINT        NOT NULL,
    stage          VARCHAR(20)   NOT NULL,
    decision       VARCHAR(20)   NOT NULL,
    comments       VARCHAR(1000) NULL,
    created_at     DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_approval_stage UNIQUE (resignation_id, stage),
    CONSTRAINT ck_approval_stage CHECK (stage IN ('MANAGER', 'HR')),
    CONSTRAINT ck_approval_decision CHECK (decision IN ('APPROVED', 'REJECTED')),
    CONSTRAINT fk_approval_resignation FOREIGN KEY (resignation_id) REFERENCES resignations (id),
    CONSTRAINT fk_approval_approver FOREIGN KEY (approver_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(20)  NOT NULL,
    title      VARCHAR(200) NOT NULL,
    message    VARCHAR(500) NOT NULL,
    link       VARCHAR(100) NOT NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_notifications_user_read (user_id, is_read),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS chat_history (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT        NOT NULL,
    question   VARCHAR(500)  NOT NULL,
    answer     VARCHAR(4000) NOT NULL,
    created_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_chat_history_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Private notes of one user. No endpoint returns the notes of somebody else.
CREATE TABLE IF NOT EXISTS calendar_notes (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT        NOT NULL,
    title      VARCHAR(120)  NOT NULL,
    details    VARCHAR(1000) NULL,
    note_date  DATE          NOT NULL,
    note_time  TIME          NULL,
    color      VARCHAR(20)   NOT NULL,
    -- TRUE once the reminder was sent, or when it is too late for one.
    reminded   BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_calendar_notes_user_date (user_id, note_date),
    INDEX idx_calendar_notes_reminder (reminded, note_date),
    CONSTRAINT ck_calendar_notes_color CHECK (color IN ('BLUE', 'PURPLE', 'PINK', 'GREEN', 'GREY')),
    CONSTRAINT fk_calendar_notes_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- One row per approved resignation whose last working day has passed.
-- It makes sure that access ends only once, so HR can activate the account again.
CREATE TABLE IF NOT EXISTS offboardings (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    resignation_id BIGINT      NOT NULL,
    created_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_offboardings_resignation UNIQUE (resignation_id),
    CONSTRAINT fk_offboardings_resignation FOREIGN KEY (resignation_id) REFERENCES resignations (id)
);

-- Employees who forgot their password. The row disappears when they can sign in again.
CREATE TABLE IF NOT EXISTS password_reset_requests (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_password_reset_requests_user UNIQUE (user_id),
    CONSTRAINT fk_password_reset_requests_user FOREIGN KEY (user_id) REFERENCES users (id)
);
