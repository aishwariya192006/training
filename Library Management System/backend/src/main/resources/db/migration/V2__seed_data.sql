-- Flyway Migration V2: Seed Categories, Books, Physical Copies, Demo Accounts, Loans, Fines & Reservations
-- Default demo password for all seeded accounts: Password@123

INSERT INTO categories (id, name, code, description, active) VALUES
(1, 'Computer Science', 'CS', 'Algorithms, operating systems, compilers, and distributed computing.', TRUE),
(2, 'Software Architecture', 'ARCH', 'Clean code, system design, domain-driven design, and microservices.', TRUE),
(3, 'Database Systems', 'DB', 'Relational internals, query optimization, indexing, and SQL modeling.', TRUE),
(4, 'Artificial Intelligence', 'AI', 'Machine learning, deep learning, statistics, and optimization.', TRUE),
(5, 'Engineering Leadership', 'LEAD', 'Technical mentorship, engineering culture, and product delivery.', TRUE);

INSERT INTO books (id, isbn, title, subtitle, author, publisher, publication_year, language, edition, shelf_location, description, category_id, active) VALUES
(1, '978-0134685991', 'Effective Java', 'Best Practices for the Java Platform', 'Joshua Bloch', 'Addison-Wesley', 2018, 'English', '3rd Edition', 'A-101',
 'Comprehensive guide to Java idioms, generics, lambdas, concurrency, and serialization.', 1, TRUE),
(2, '978-1449373320', 'Designing Data-Intensive Applications', 'The Big Ideas Behind Reliable, Scalable Systems', 'Martin Kleppmann', 'O''Reilly Media', 2017, 'English', '1st Edition', 'B-204',
 'Foundational principles of distributed databases, replication, partitioning, and stream processing.', 2, TRUE),
(3, '978-0132350884', 'Clean Code', 'A Handbook of Agile Software Craftsmanship', 'Robert C. Martin', 'Prentice Hall', 2008, 'English', '1st Edition', 'B-102',
 'Practical guidelines for naming, functions, unit testing, refactoring, and clean boundaries.', 2, TRUE),
(4, '978-0262046305', 'Introduction to Algorithms', 'CLRS Comprehensive Reference', 'Thomas H. Cormen et al.', 'MIT Press', 2022, 'English', '4th Edition', 'A-012',
 'Rigorous coverage of graph algorithms, dynamic programming, amortized analysis, and data structures.', 1, TRUE),
(5, '978-1492082798', 'Database Internals', 'A Deep Dive into How Distributed Data Systems Work', 'Alex Petrov', 'O''Reilly Media', 2019, 'English', '1st Edition', 'C-301',
 'B-Trees, LSM-Trees, storage engines, consensus protocols, and distributed transaction mechanics.', 3, TRUE),
(6, '978-1098125974', 'Hands-On Machine Learning', 'Concepts, Tools, and Techniques to Build Intelligent Systems', 'Aurélien Géron', 'O''Reilly Media', 2022, 'English', '3rd Edition', 'D-405',
 'End-to-end ML pipelines using Scikit-Learn, Keras, and TensorFlow.', 4, TRUE),
(7, '978-1491950357', 'Building Microservices', 'Designing Fine-Grained Systems', 'Sam Newman', 'O''Reilly Media', 2021, 'English', '2nd Edition', 'B-210',
 'Service decomposition, deployment strategies, observability, and resilient communication.', 2, TRUE),
(8, '978-1732265103', 'The Staff Engineer''s Path', 'A Guide for Individual Contributors Navigating Growth', 'Tanya Reilly', 'O''Reilly Media', 2022, 'English', '1st Edition', 'E-501',
 'Technical strategy, architectural alignment, and high-leverage engineering leadership.', 5, TRUE);

INSERT INTO book_copies (id, book_id, barcode, condition_status, status, rack_code) VALUES
(1, 1, 'LIB-1001', 'GOOD', 'AVAILABLE', 'RACK-A1'),
(2, 1, 'LIB-1002', 'GOOD', 'BORROWED', 'RACK-A1'),
(3, 1, 'LIB-1003', 'NEW', 'AVAILABLE', 'RACK-A1'),
(4, 2, 'LIB-2001', 'GOOD', 'BORROWED', 'RACK-B2'),
(5, 2, 'LIB-2002', 'FAIR', 'BORROWED', 'RACK-B2'),
(6, 3, 'LIB-3001', 'GOOD', 'AVAILABLE', 'RACK-B1'),
(7, 3, 'LIB-3002', 'GOOD', 'AVAILABLE', 'RACK-B1'),
(8, 4, 'LIB-4001', 'NEW', 'AVAILABLE', 'RACK-A2'),
(9, 4, 'LIB-4002', 'DAMAGED', 'MAINTENANCE', 'RACK-A2'),
(10, 5, 'LIB-5001', 'GOOD', 'BORROWED', 'RACK-C1'),
(11, 5, 'LIB-5002', 'GOOD', 'AVAILABLE', 'RACK-C1'),
(12, 6, 'LIB-6001', 'NEW', 'AVAILABLE', 'RACK-D1'),
(13, 6, 'LIB-6002', 'GOOD', 'AVAILABLE', 'RACK-D1'),
(14, 7, 'LIB-7001', 'GOOD', 'AVAILABLE', 'RACK-B3'),
(15, 8, 'LIB-8001', 'NEW', 'AVAILABLE', 'RACK-E1'),
(16, 8, 'LIB-8002', 'GOOD', 'AVAILABLE', 'RACK-E1');

-- Demo Accounts (Password for all: Password@123)
INSERT INTO users (id, full_name, email, password, phone, role, membership_code, membership_tier, max_borrow_limit, loan_days_allowed, account_status) VALUES
(1, 'Dr. Kavita Iyer (Admin)', 'admin@athenalms.local', '$2a$10$.HKkQtVbmffrTuhrR3RuI.TDzxkCIu4sEBjQ9iT2JheG9PphvrFLu', '+91-98100-10001', 'ADMIN', 'MEM-2026-0001', 'FACULTY', 10, 30, 'ACTIVE'),
(2, 'Arjun Menon (Librarian)', 'librarian@athenalms.local', '$2a$10$.HKkQtVbmffrTuhrR3RuI.TDzxkCIu4sEBjQ9iT2JheG9PphvrFLu', '+91-98100-10002', 'LIBRARIAN', 'MEM-2026-0002', 'FACULTY', 10, 30, 'ACTIVE'),
(3, 'Aishwariya J (Member)', 'member@athenalms.local', '$2a$10$.HKkQtVbmffrTuhrR3RuI.TDzxkCIu4sEBjQ9iT2JheG9PphvrFLu', '+91-98400-22001', 'MEMBER', 'MEM-2026-0003', 'PREMIUM', 5, 21, 'ACTIVE'),
(4, 'Vishal K (Member)', 'vishal@athenalms.local', '$2a$10$.HKkQtVbmffrTuhrR3RuI.TDzxkCIu4sEBjQ9iT2JheG9PphvrFLu', '+91-98400-22002', 'MEMBER', 'MEM-2026-0004', 'STANDARD', 3, 14, 'ACTIVE'),
(5, 'Priya Nair (Faculty)', 'priya@athenalms.local', '$2a$10$.HKkQtVbmffrTuhrR3RuI.TDzxkCIu4sEBjQ9iT2JheG9PphvrFLu', '+91-98400-22003', 'MEMBER', 'MEM-2026-0005', 'FACULTY', 8, 30, 'ACTIVE');

-- Active, Overdue, and Returned Loans
INSERT INTO borrow_records (id, loan_code, book_copy_id, member_id, issued_by_id, borrowed_at, due_at, returned_at, renewal_count, status, remarks) VALUES
(1, 'LN-2026-00001', 2, 3, 2, DATE_SUB(NOW(6), INTERVAL 5 DAY), DATE_ADD(NOW(6), INTERVAL 16 DAY), NULL, 0, 'BORROWED', 'Issued at main desk'),
(2, 'LN-2026-00002', 4, 3, 2, DATE_SUB(NOW(6), INTERVAL 25 DAY), DATE_SUB(NOW(6), INTERVAL 4 DAY), NULL, 1, 'OVERDUE', '4 days past due date'),
(3, 'LN-2026-00003', 5, 4, 2, DATE_SUB(NOW(6), INTERVAL 6 DAY), DATE_ADD(NOW(6), INTERVAL 8 DAY), NULL, 0, 'BORROWED', 'Standard 14-day loan'),
(4, 'LN-2026-00004', 10, 5, 2, DATE_SUB(NOW(6), INTERVAL 10 DAY), DATE_ADD(NOW(6), INTERVAL 20 DAY), NULL, 0, 'BORROWED', 'Faculty semester reference'),
(5, 'LN-2026-00005', 6, 4, 2, DATE_SUB(NOW(6), INTERVAL 22 DAY), DATE_SUB(NOW(6), INTERVAL 8 DAY), DATE_SUB(NOW(6), INTERVAL 5 DAY), 0, 'RETURNED', 'Returned 3 days late');

-- Historical Fine on Loan #5 + Unpaid Accrued Fine placeholder not yet created until return; Loan #5 already has a fine
INSERT INTO fines (id, borrow_record_id, member_id, days_overdue, daily_rate, amount, status, paid_at, waived_by_id, notes) VALUES
(1, 5, 4, 3, 10.00, 30.00, 'UNPAID', NULL, NULL, 'Late return of Clean Code (3 days overdue)');

-- Reservation on Designing Data-Intensive Applications (all copies currently borrowed!)
INSERT INTO reservations (id, book_id, member_id, assigned_copy_id, status, requested_at, ready_at, expires_at) VALUES
(1, 2, 5, NULL, 'PENDING', DATE_SUB(NOW(6), INTERVAL 1 DAY), NULL, NULL);

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, details, created_at) VALUES
(1, 1, 'CATALOG_INITIALIZED', 'SYSTEM', 1, 'Seeded 8 books, 16 physical copies, and 5 library accounts', DATE_SUB(NOW(6), INTERVAL 10 DAY)),
(2, 2, 'LOAN_ISSUED', 'BORROW_RECORD', 1, 'Issued LIB-1002 (Effective Java) to MEM-2026-0003', DATE_SUB(NOW(6), INTERVAL 5 DAY)),
(3, 2, 'LOAN_RETURNED_WITH_FINE', 'BORROW_RECORD', 5, 'Returned LIB-3001 with 30.00 overdue fine', DATE_SUB(NOW(6), INTERVAL 5 DAY));
