-- =====================================================
-- Database Schema for Document Service
-- PostgreSQL Database Schema
-- =====================================================

-- =====================================================
-- Table: document_categories
-- Mô tả: Bảng lưu trữ các loại tài liệu
-- =====================================================
CREATE TABLE document_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    CONSTRAINT chk_document_categories_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED'))
);

-- Indexes for document_categories
CREATE INDEX idx_document_categories_status ON document_categories(status);
CREATE INDEX idx_document_categories_created_at ON document_categories(created_at);
CREATE INDEX idx_document_categories_name ON document_categories(name);

-- Comments for document_categories
COMMENT ON TABLE document_categories IS 'Bảng lưu trữ các loại tài liệu';
COMMENT ON COLUMN document_categories.id IS 'ID duy nhất của loại tài liệu';
COMMENT ON COLUMN document_categories.name IS 'Tên loại tài liệu';
COMMENT ON COLUMN document_categories.description IS 'Mô tả loại tài liệu';
COMMENT ON COLUMN document_categories.status IS 'Trạng thái: ACTIVE, INACTIVE, DELETED, etc.';

-- =====================================================
-- Table: document_category_roles
-- Mô tả: Bảng lưu trữ các vai trò được gán cho loại tài liệu
-- =====================================================
CREATE TABLE document_category_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID NOT NULL,
    role VARCHAR(100) NOT NULL,
    CONSTRAINT fk_document_category_roles_category 
        FOREIGN KEY (category_id) 
        REFERENCES document_categories(id) 
        ON DELETE CASCADE,
    CONSTRAINT uk_document_category_roles_category_role 
        UNIQUE (category_id, role)
);

-- Indexes for document_category_roles
CREATE INDEX idx_document_category_roles_category_id ON document_category_roles(category_id);
CREATE INDEX idx_document_category_roles_role ON document_category_roles(role);
CREATE INDEX idx_document_category_roles_category_role ON document_category_roles(category_id, role);

-- Comments for document_category_roles
COMMENT ON TABLE document_category_roles IS 'Bảng lưu trữ các vai trò được gán cho loại tài liệu';
COMMENT ON COLUMN document_category_roles.id IS 'ID duy nhất của bản ghi';
COMMENT ON COLUMN document_category_roles.category_id IS 'ID của loại tài liệu';
COMMENT ON COLUMN document_category_roles.role IS 'Vai trò (STUDENT_MASTER, STUDENT_DOCTORAL, etc.)';

-- =====================================================
-- Table: student_documents
-- Mô tả: Bảng lưu trữ các tài liệu dành cho học viên
-- =====================================================
CREATE TABLE student_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    category_id UUID NOT NULL,
    file_name VARCHAR(500),
    file_url VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    CONSTRAINT fk_student_documents_category 
        FOREIGN KEY (category_id) 
        REFERENCES document_categories(id) 
        ON DELETE RESTRICT,
    CONSTRAINT chk_student_documents_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED'))
);

-- Indexes for student_documents
CREATE INDEX idx_student_documents_category_id ON student_documents(category_id);
CREATE INDEX idx_student_documents_status ON student_documents(status);
CREATE INDEX idx_student_documents_created_at ON student_documents(created_at);
CREATE INDEX idx_student_documents_title ON student_documents(title);

-- Comments for student_documents
COMMENT ON TABLE student_documents IS 'Bảng lưu trữ các tài liệu dành cho học viên';
COMMENT ON COLUMN student_documents.id IS 'ID duy nhất của tài liệu';
COMMENT ON COLUMN student_documents.title IS 'Tiêu đề tài liệu';
COMMENT ON COLUMN student_documents.description IS 'Mô tả tài liệu';
COMMENT ON COLUMN student_documents.category_id IS 'ID của loại tài liệu';
COMMENT ON COLUMN student_documents.file_name IS 'Tên file';
COMMENT ON COLUMN student_documents.file_url IS 'URL của file';
COMMENT ON COLUMN student_documents.status IS 'Trạng thái: ACTIVE, INACTIVE, DELETED, etc.';

-- =====================================================
-- Table: student_document_roles
-- Mô tả: Bảng lưu trữ các vai trò được gán cho tài liệu học viên
-- =====================================================
CREATE TABLE student_document_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_document_id UUID NOT NULL,
    role VARCHAR(100) NOT NULL,
    CONSTRAINT fk_student_document_roles_document 
        FOREIGN KEY (student_document_id) 
        REFERENCES student_documents(id) 
        ON DELETE CASCADE,
    CONSTRAINT uk_student_document_roles_document_role 
        UNIQUE (student_document_id, role)
);

-- Indexes for student_document_roles
CREATE INDEX idx_student_document_roles_document_id ON student_document_roles(student_document_id);
CREATE INDEX idx_student_document_roles_role ON student_document_roles(role);
CREATE INDEX idx_student_document_roles_document_role ON student_document_roles(student_document_id, role);

-- Comments for student_document_roles
COMMENT ON TABLE student_document_roles IS 'Bảng lưu trữ các vai trò được gán cho tài liệu học viên';
COMMENT ON COLUMN student_document_roles.id IS 'ID duy nhất của bản ghi';
COMMENT ON COLUMN student_document_roles.student_document_id IS 'ID của tài liệu học viên';
COMMENT ON COLUMN student_document_roles.role IS 'Vai trò (STUDENT_MASTER, STUDENT_DOCTORAL, etc.)';

-- =====================================================
-- Table: student_document_cohorts
-- Mô tả: Bảng lưu trữ các khóa học được gán cho tài liệu học viên
-- =====================================================
CREATE TABLE student_document_cohorts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_document_id UUID NOT NULL,
    cohort VARCHAR(100) NOT NULL,
    CONSTRAINT fk_student_document_cohorts_document 
        FOREIGN KEY (student_document_id) 
        REFERENCES student_documents(id) 
        ON DELETE CASCADE,
    CONSTRAINT uk_student_document_cohorts_document_cohort 
        UNIQUE (student_document_id, cohort)
);

-- Indexes for student_document_cohorts
CREATE INDEX idx_student_document_cohorts_document_id ON student_document_cohorts(student_document_id);
CREATE INDEX idx_student_document_cohorts_cohort ON student_document_cohorts(cohort);
CREATE INDEX idx_student_document_cohorts_document_cohort ON student_document_cohorts(student_document_id, cohort);

-- Comments for student_document_cohorts
COMMENT ON TABLE student_document_cohorts IS 'Bảng lưu trữ các khóa học được gán cho tài liệu học viên';
COMMENT ON COLUMN student_document_cohorts.id IS 'ID duy nhất của bản ghi';
COMMENT ON COLUMN student_document_cohorts.student_document_id IS 'ID của tài liệu học viên';
COMMENT ON COLUMN student_document_cohorts.cohort IS 'Khóa học (ví dụ: K1, K2, 2022-2024, etc.)';

-- =====================================================
-- Relationship Summary
-- =====================================================
-- document_categories (1) -> (N) document_category_roles
-- document_categories (1) -> (N) student_documents
-- student_documents (1) -> (N) student_document_roles
-- student_documents (1) -> (N) student_document_cohorts
-- =====================================================

