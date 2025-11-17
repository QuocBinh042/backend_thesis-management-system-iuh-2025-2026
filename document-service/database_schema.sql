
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

-- Indexes cho document_categories
-- Index cho filter theo status (thường dùng trong findAll, dropdown)
CREATE INDEX idx_document_categories_status ON document_categories(status);

-- Composite index cho query: status + created_at (cho pagination và sorting)
-- Query pattern: WHERE status = ? ORDER BY created_at DESC
CREATE INDEX idx_document_categories_status_created_at ON document_categories(status, created_at DESC);

-- Index cho search theo name (LIKE queries)
-- PostgreSQL có thể sử dụng index này cho prefix matching
CREATE INDEX idx_document_categories_name ON document_categories(name);

-- Partial index cho active categories (tối ưu cho dropdown query)
-- Chỉ index các record có status = 'ACTIVE', giảm kích thước index
CREATE INDEX idx_document_categories_active ON document_categories(id, name, description) 
    WHERE status = 'ACTIVE';

-- Comments for document_categories
COMMENT ON TABLE document_categories IS 'Bảng lưu trữ các loại tài liệu';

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

-- Indexes cho document_category_roles
-- UNIQUE constraint đã tự động tạo index cho (category_id, role) - đủ cho hầu hết queries
-- Index riêng cho category_id (cho query findByCategoryId)
CREATE INDEX idx_document_category_roles_category_id ON document_category_roles(category_id);

-- Comments for document_category_roles
COMMENT ON TABLE document_category_roles IS 'Bảng lưu trữ các vai trò được gán cho loại tài liệu';

-- =====================================================
-- Table: student_documents
-- Mô tả: Bảng lưu trữ các tài liệu dành cho học viên
-- =====================================================
CREATE TABLE student_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    category_id UUID NOT NULL,
    master_track VARCHAR(20), -- Hướng đào tạo: RESEARCH hoặc APPLICATION (chỉ có ở MASTER level)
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
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_student_documents_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED')),
    CONSTRAINT chk_student_documents_master_track CHECK (master_track IN ('RESEARCH', 'APPLICATION'))
);

-- Indexes cho student_documents
-- Index cho foreign key category_id (thường dùng trong JOIN và filter)
CREATE INDEX idx_student_documents_category_id ON student_documents(category_id);

-- Composite index cho query: category_id + status (filter theo category và status)
CREATE INDEX idx_student_documents_category_status ON student_documents(category_id, status);

-- Composite index cho query: status + created_at (cho pagination và sorting)
-- Query pattern: WHERE status = ? ORDER BY created_at DESC
CREATE INDEX idx_student_documents_status_created_at ON student_documents(status, created_at DESC);

-- Composite index cho query phổ biến: category_id + status + created_at
-- Covering index cho các query filter theo category và status, sort by created_at
CREATE INDEX idx_student_documents_category_status_created_at ON student_documents(category_id, status, created_at DESC);

-- Comments for student_documents
COMMENT ON TABLE student_documents IS 'Bảng lưu trữ các tài liệu dành cho học viên';
COMMENT ON COLUMN student_documents.master_track IS 'Hướng đào tạo: RESEARCH (Nghiên cứu) hoặc APPLICATION (Ứng dụng). Chỉ có ở MASTER level, DOCTORAL không có. Optional field.';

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

-- Indexes cho student_document_roles
-- UNIQUE constraint đã tự động tạo index cho (student_document_id, role) - đủ cho EXISTS queries
-- Index riêng cho student_document_id (cho query findByStudentDocumentId)
CREATE INDEX idx_student_document_roles_document_id ON student_document_roles(student_document_id);

-- Comments for student_document_roles
COMMENT ON TABLE student_document_roles IS 'Bảng lưu trữ các vai trò được gán cho tài liệu học viên';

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

-- Indexes cho student_document_cohorts
-- UNIQUE constraint đã tự động tạo index cho (student_document_id, cohort) - đủ cho EXISTS queries
-- Index riêng cho student_document_id (cho query findByStudentDocumentId)
CREATE INDEX idx_student_document_cohorts_document_id ON student_document_cohorts(student_document_id);

-- Comments for student_document_cohorts
COMMENT ON TABLE student_document_cohorts IS 'Bảng lưu trữ các khóa học được gán cho tài liệu học viên';

-- =====================================================
-- Table: document_files
-- Mô tả: Bảng lưu trữ thông tin file vật lý của tài liệu học viên (MinIO)
-- =====================================================
CREATE TABLE document_files (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_document_id UUID NOT NULL UNIQUE,
    file_name VARCHAR(500) NOT NULL,
    original_file_name VARCHAR(500) NOT NULL,
    content_type VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    bucket_name VARCHAR(255) NOT NULL,
    object_name VARCHAR(500) NOT NULL UNIQUE,
    file_url VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    CONSTRAINT fk_document_files_student_document
        FOREIGN KEY (student_document_id)
        REFERENCES student_documents(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_document_files_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED'))
);

-- Indexes cho document_files
-- UNIQUE constraint trên student_document_id đã tự động tạo index - không cần index riêng
CREATE INDEX idx_document_files_bucket_object ON document_files(bucket_name, object_name);

-- Comments for document_files
COMMENT ON TABLE document_files IS 'Bảng lưu trữ metadata file của tài liệu học viên, được lưu trên MinIO';

-- =====================================================
-- Relationship Summary
-- =====================================================
-- document_categories (1) -> (N) document_category_roles
-- document_categories (1) -> (N) student_documents
-- student_documents (1) -> (N) student_document_roles
-- student_documents (1) -> (N) student_document_cohorts
-- student_documents (1) -> (1) document_files
-- =====================================================

-- =====================================================
-- Table: student_submission_documents
-- Mô tả: Bảng lưu trữ các hồ sơ mà student submit (ví dụ: đề cương)
-- =====================================================
CREATE TABLE student_submission_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    file_name VARCHAR(500),
    file_url VARCHAR(1000),
    student_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes cho student_submission_documents
CREATE INDEX idx_student_submission_documents_student_id ON student_submission_documents(student_id);
CREATE INDEX idx_student_submission_documents_created_at ON student_submission_documents(created_at DESC);

-- Comments for student_submission_documents
COMMENT ON TABLE student_submission_documents IS 'Bảng lưu trữ các hồ sơ mà student submit (ví dụ: đề cương)';
COMMENT ON COLUMN student_submission_documents.title IS 'Tiêu đề hồ sơ (thường là tên file)';
COMMENT ON COLUMN student_submission_documents.file_name IS 'Tên file đã upload';
COMMENT ON COLUMN student_submission_documents.file_url IS 'URL của file trong MinIO';
COMMENT ON COLUMN student_submission_documents.student_id IS 'ID của student submit hồ sơ';

-- =====================================================
-- Index Optimization Notes
-- =====================================================
-- 1. Composite indexes được sắp xếp theo thứ tự sử dụng trong WHERE clause
-- 2. Partial indexes giảm kích thước và tăng tốc độ cho các query filter theo status = ACTIVE
-- 3. UNIQUE constraints tự động tạo index, không cần tạo thêm composite index trùng lặp
-- 4. Indexes cho LIKE queries chỉ hiệu quả với prefix matching (LIKE 'prefix%')
-- 5. Full-text search (LIKE '%keyword%') không thể sử dụng index hiệu quả, cần xem xét GIN index hoặc full-text search
-- =====================================================
