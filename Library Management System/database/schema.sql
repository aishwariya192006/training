-- Standalone MySQL 8 Database Setup Script for Library Management System
-- Note: Flyway automatically executes V1__initial_schema.sql and V2__seed_data.sql on backend startup.

CREATE DATABASE IF NOT EXISTS library_management_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_management_db;

-- Tables created by Flyway V1:
--   users, categories, books, book_copies, borrow_records,
--   fines, reservations, audit_logs
-- See backend/src/main/resources/db/migration/V1__initial_schema.sql for full DDL.
