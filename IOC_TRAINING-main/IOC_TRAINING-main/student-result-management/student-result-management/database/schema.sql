-- Student Result Management System - MySQL 8 schema
-- Optional: the Spring Boot app creates/updates these tables automatically (ddl-auto=update).
-- Run this file only if you want to create the tables manually first.

CREATE DATABASE IF NOT EXISTS student_result_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_result_db;

CREATE TABLE IF NOT EXISTS users (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(255) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(20)  NOT NULL,              -- ADMIN / FACULTY / STUDENT
    name      VARCHAR(255),
    email     VARCHAR(255),
    active    BIT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS departments (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    code  VARCHAR(20)  NOT NULL UNIQUE,
    name  VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS semesters (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    semester_number  INT          NOT NULL UNIQUE,
    name             VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    register_number  VARCHAR(30)  NOT NULL UNIQUE,          -- no duplicate register numbers
    name             VARCHAR(255) NOT NULL,
    email            VARCHAR(255),
    phone            VARCHAR(255),
    department_id    BIGINT NOT NULL,
    semester_id      BIGINT NOT NULL,
    user_id          BIGINT UNIQUE,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (semester_id)   REFERENCES semesters(id),
    FOREIGN KEY (user_id)       REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS faculty (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id    VARCHAR(30)  NOT NULL UNIQUE,
    name           VARCHAR(255) NOT NULL,
    email          VARCHAR(255),
    phone          VARCHAR(255),
    department_id  BIGINT NOT NULL,
    user_id        BIGINT UNIQUE,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (user_id)       REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS subjects (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(30)  NOT NULL UNIQUE,            -- no duplicate subject codes
    name           VARCHAR(255) NOT NULL,
    credits        INT NOT NULL,
    department_id  BIGINT NOT NULL,
    semester_id    BIGINT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (semester_id)   REFERENCES semesters(id)
);

CREATE TABLE IF NOT EXISTS faculty_subjects (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    faculty_id  BIGINT NOT NULL,
    subject_id  BIGINT NOT NULL,
    UNIQUE KEY uq_faculty_subject (faculty_id, subject_id),
    FOREIGN KEY (faculty_id) REFERENCES faculty(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE IF NOT EXISTS marks (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL,
    subject_id      BIGINT NOT NULL,
    internal_marks  INT NOT NULL,
    external_marks  INT NOT NULL,
    total_marks     INT,
    grade           VARCHAR(255),
    grade_point     DOUBLE,
    status          VARCHAR(255),                           -- PASS / FAIL
    submitted       BIT(1) NOT NULL DEFAULT 0,
    updated_at      DATETIME(6),
    UNIQUE KEY uq_student_subject (student_id, subject_id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE IF NOT EXISTS results (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id    BIGINT NOT NULL,
    semester_id   BIGINT NOT NULL,
    total_marks   INT,
    sgpa          DOUBLE,
    cgpa          DOUBLE,
    status        VARCHAR(255),
    published     BIT(1) NOT NULL DEFAULT 0,
    published_at  DATETIME(6),
    UNIQUE KEY uq_student_semester (student_id, semester_id),
    FOREIGN KEY (student_id)  REFERENCES students(id),
    FOREIGN KEY (semester_id) REFERENCES semesters(id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NULL,                                -- NULL = admin activity log
    message     VARCHAR(500) NOT NULL,
    created_at  DATETIME(6),
    seen        BIT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- configurable grading rules + pass mark (used by the Admin "Grading Rules" page)
CREATE TABLE IF NOT EXISTS grade_rules (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade        VARCHAR(5) NOT NULL,
    min_marks    INT        NOT NULL,
    grade_point  DOUBLE     NOT NULL
);

CREATE TABLE IF NOT EXISTS settings (
    setting_key    VARCHAR(100) PRIMARY KEY,
    setting_value  VARCHAR(255)
);

-- Sample data (departments, semesters, grading rules, users, subjects) is inserted
-- automatically by the backend (DataInitializer) the first time the app starts.
