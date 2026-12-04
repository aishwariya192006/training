-- Flyway Migration V1: Initial Relational Schema for Library Management System (MySQL 8)

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NULL,
    role VARCHAR(30) NOT NULL,
    membership_code VARCHAR(30) NOT NULL,
    membership_tier VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    max_borrow_limit INT NOT NULL DEFAULT 3,
    loan_days_allowed INT NOT NULL DEFAULT 14,
    account_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_users_email UNIQUE (email),
    CONSTRAINT uk_lms_users_member_code UNIQUE (membership_code),
    INDEX idx_lms_users_role_status (role, account_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(30) NOT NULL,
    description TEXT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_categories_name UNIQUE (name),
    CONSTRAINT uk_lms_categories_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    subtitle VARCHAR(200) NULL,
    author VARCHAR(160) NOT NULL,
    publisher VARCHAR(120) NULL,
    publication_year INT NULL,
    language VARCHAR(50) NOT NULL DEFAULT 'English',
    edition VARCHAR(50) NULL,
    shelf_location VARCHAR(60) NOT NULL,
    description TEXT NULL,
    category_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_books_isbn UNIQUE (isbn),
    CONSTRAINT fk_lms_books_category FOREIGN KEY (category_id)
        REFERENCES categories (id) ON DELETE RESTRICT,
    INDEX idx_lms_books_category_active (category_id, active),
    INDEX idx_lms_books_title_author (title, author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE book_copies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    barcode VARCHAR(40) NOT NULL,
    condition_status VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    rack_code VARCHAR(40) NOT NULL,
    acquired_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_copies_barcode UNIQUE (barcode),
    CONSTRAINT fk_lms_copies_book FOREIGN KEY (book_id)
        REFERENCES books (id) ON DELETE CASCADE,
    INDEX idx_lms_copies_book_status (book_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE borrow_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_code VARCHAR(30) NOT NULL,
    book_copy_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    issued_by_id BIGINT NULL,
    borrowed_at DATETIME(6) NOT NULL,
    due_at DATETIME(6) NOT NULL,
    returned_at DATETIME(6) NULL,
    renewal_count INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'BORROWED',
    remarks VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_loans_code UNIQUE (loan_code),
    CONSTRAINT fk_lms_loans_copy FOREIGN KEY (book_copy_id)
        REFERENCES book_copies (id) ON DELETE RESTRICT,
    CONSTRAINT fk_lms_loans_member FOREIGN KEY (member_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_lms_loans_issuer FOREIGN KEY (issued_by_id)
        REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_lms_loans_member_status (member_id, status),
    INDEX idx_lms_loans_due_status (due_at, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE fines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    borrow_record_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    days_overdue INT NOT NULL,
    daily_rate DECIMAL(10, 2) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    paid_at DATETIME(6) NULL,
    waived_by_id BIGINT NULL,
    notes VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_lms_fines_loan UNIQUE (borrow_record_id),
    CONSTRAINT fk_lms_fines_loan FOREIGN KEY (borrow_record_id)
        REFERENCES borrow_records (id) ON DELETE CASCADE,
    CONSTRAINT fk_lms_fines_member FOREIGN KEY (member_id)
        REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_lms_fines_waiver FOREIGN KEY (waived_by_id)
        REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_lms_fines_member_status (member_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    assigned_copy_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    requested_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ready_at DATETIME(6) NULL,
    expires_at DATETIME(6) NULL,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_lms_res_book FOREIGN KEY (book_id)
        REFERENCES books (id) ON DELETE CASCADE,
    CONSTRAINT fk_lms_res_member FOREIGN KEY (member_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_lms_res_copy FOREIGN KEY (assigned_copy_id)
        REFERENCES book_copies (id) ON DELETE SET NULL,
    INDEX idx_lms_res_book_status (book_id, status),
    INDEX idx_lms_res_member_status (member_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id BIGINT NULL,
    details TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_lms_audit_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_lms_audit_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
