-- =========================================================
-- V1__initial_schema.sql
-- Online Center of Information Security (PostgreSQL)
-- =========================================================

-- Needed for gen_random_uuid()
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ---------------------------------------------------------
-- ENUM TYPES (safe create)
-- ---------------------------------------------------------
DO $$
BEGIN
CREATE TYPE user_role AS ENUM ('ADMIN', 'USER');
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;

DO $$
BEGIN
CREATE TYPE volunteer_status AS ENUM ('PENDING', 'APPROVED', 'BLOCKED');
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;

DO $$
BEGIN
CREATE TYPE access_level AS ENUM ('INTRO_ONLY', 'FULL');
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;

DO $$
BEGIN
CREATE TYPE review_action AS ENUM ('APPROVE', 'REJECT', 'BLOCK', 'UNBLOCK');
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;

-- ---------------------------------------------------------
-- TABLE: app_users
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS app_users (
                                         id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    role            user_role NOT NULL DEFAULT 'USER',
    volunteer_status volunteer_status NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_app_users_email
    ON app_users(email);

CREATE INDEX IF NOT EXISTS idx_app_users_volunteer_status
    ON app_users(volunteer_status);

-- ---------------------------------------------------------
-- TABLE: learning_modules
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS learning_modules (
                                                id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title             VARCHAR(500) NOT NULL,
    short_description TEXT,
    content           TEXT NOT NULL,
    access_level      access_level NOT NULL DEFAULT 'FULL',
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_learning_modules_access_level
    ON learning_modules(access_level);

-- ---------------------------------------------------------
-- TABLE: checklists
-- items: JSON array of checklist items
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS checklists (
                                          id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title      VARCHAR(500) NOT NULL,
    items      JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

-- ---------------------------------------------------------
-- TABLE: quizzes
-- questions: JSON array of questions
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS quizzes (
                                       id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title      VARCHAR(500) NOT NULL,
    questions  JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

-- ---------------------------------------------------------
-- TABLE: quiz_submissions
-- answers: JSON payload with user's answers
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_submissions (
                                                id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL,
    quiz_id      UUID NOT NULL,
    answers      JSONB NOT NULL,
    score        DOUBLE PRECISION NOT NULL,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_quiz_submissions_user
    FOREIGN KEY (user_id) REFERENCES app_users(id) ON DELETE CASCADE,

    CONSTRAINT fk_quiz_submissions_quiz
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
    );

CREATE INDEX IF NOT EXISTS idx_quiz_submissions_user_id
    ON quiz_submissions(user_id);

CREATE INDEX IF NOT EXISTS idx_quiz_submissions_quiz_id
    ON quiz_submissions(quiz_id);

-- ---------------------------------------------------------
-- TABLE: admin_review_logs
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin_review_logs (
                                                 id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_id   UUID NOT NULL,
    user_id    UUID NOT NULL,
    action     review_action NOT NULL,
    note       TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_admin_review_logs_admin
    FOREIGN KEY (admin_id) REFERENCES app_users(id) ON DELETE CASCADE,

    CONSTRAINT fk_admin_review_logs_user
    FOREIGN KEY (user_id) REFERENCES app_users(id) ON DELETE CASCADE
    );

CREATE INDEX IF NOT EXISTS idx_admin_review_logs_admin_id
    ON admin_review_logs(admin_id);

CREATE INDEX IF NOT EXISTS idx_admin_review_logs_user_id
    ON admin_review_logs(user_id);

CREATE INDEX IF NOT EXISTS idx_admin_review_logs_created_at
    ON admin_review_logs(created_at);

-- ---------------------------------------------------------
-- updated_at auto-update trigger
-- ---------------------------------------------------------
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_update_app_users_updated_at ON app_users;

CREATE TRIGGER trg_update_app_users_updated_at
    BEFORE UPDATE ON app_users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();