-- =============================================================================
-- V2 — Payment transaction table for transfer confirmations and invoice emails
-- =============================================================================

CREATE TABLE IF NOT EXISTS payment_transactions (
    payment_id SERIAL PRIMARY KEY,
    transaction_id VARCHAR(100) NOT NULL UNIQUE,
    student_email VARCHAR(255) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    course_id VARCHAR(100) NOT NULL,
    course_title VARCHAR(255) NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    teacher_name VARCHAR(100) NOT NULL,
    teacher_email VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    confirmed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    invoice_queued_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    updated_by VARCHAR(50) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_payment_transactions_student_email
    ON payment_transactions(student_email);

CREATE INDEX IF NOT EXISTS idx_payment_transactions_course_id
    ON payment_transactions(course_id);
