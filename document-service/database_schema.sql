-- =====================================================
-- Database Schema for Document Service
-- PostgreSQL Database Schema với Indexes tối ưu
-- =====================================================

-- =====================================================
-- Table: document_categories
-- Mô tả: Bảng lưu trữ các loại tài liệu
-- =====================================================
CREATE TABLE document_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    degree_level VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    CONSTRAINT chk_document_categories_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED')),
    CONSTRAINT chk_document_categories_degree_level CHECK (degree_level IN ('MASTER', 'DOCTORAL'))
);

-- Indexes cho document_categories
-- Index cho filter theo status (thường dùng trong findAll, dropdown)
CREATE INDEX idx_document_categories_status ON document_categories(status);

-- Index cho filter theo degree_level
CREATE INDEX idx_document_categories_degree_level ON document_categories(degree_level);

-- Composite index cho query: degree_level + status (cho filter theo degreeLevel và status)
CREATE INDEX idx_document_categories_degree_level_status ON document_categories(degree_level, status);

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
COMMENT ON COLUMN document_categories.id IS 'ID duy nhất của loại tài liệu';
COMMENT ON COLUMN document_categories.name IS 'Tên loại tài liệu';
COMMENT ON COLUMN document_categories.description IS 'Mô tả loại tài liệu';
COMMENT ON COLUMN document_categories.degree_level IS 'Cấp độ: MASTER (Thạc sĩ) hoặc DOCTORAL (Tiến sĩ)';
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

-- Indexes cho document_category_roles
-- UNIQUE constraint đã tự động tạo index cho (category_id, role)
-- Index riêng cho category_id (cho query findByCategoryId và EXISTS subquery)
CREATE INDEX idx_document_category_roles_category_id ON document_category_roles(category_id);

-- Index cho role (cho EXISTS subquery: WHERE category_id = ? AND role = ?)
-- Composite index này giúp tối ưu EXISTS query trong searchCategories
CREATE INDEX idx_document_category_roles_role_category ON document_category_roles(role, category_id);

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
    degree_level VARCHAR(20) NOT NULL,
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
    CONSTRAINT chk_student_documents_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'ARCHIVED', 'REJECTED')),
    CONSTRAINT chk_student_documents_degree_level CHECK (degree_level IN ('MASTER', 'DOCTORAL'))
);

-- Indexes cho student_documents
-- Index cho foreign key category_id (thường dùng trong JOIN và filter)
CREATE INDEX idx_student_documents_category_id ON student_documents(category_id);

-- Index cho filter theo degree_level
CREATE INDEX idx_student_documents_degree_level ON student_documents(degree_level);

-- Composite index cho query: degree_level + status (filter theo degreeLevel và status)
CREATE INDEX idx_student_documents_degree_level_status ON student_documents(degree_level, status);

-- Composite index cho query: category_id + status (filter theo category và status)
CREATE INDEX idx_student_documents_category_status ON student_documents(category_id, status);

-- Composite index cho query: category_id + degree_level + status
CREATE INDEX idx_student_documents_category_degree_level_status ON student_documents(category_id, degree_level, status);

-- Composite index cho query: status + created_at (cho pagination và sorting)
-- Query pattern: WHERE status = ? ORDER BY created_at DESC
CREATE INDEX idx_student_documents_status_created_at ON student_documents(status, created_at DESC);

-- Composite index cho query phổ biến: category_id + status + created_at
-- Covering index cho các query filter theo category và status, sort by created_at
CREATE INDEX idx_student_documents_category_status_created_at ON student_documents(category_id, status, created_at DESC);

-- Index cho search theo title (LIKE queries)
-- PostgreSQL có thể sử dụng index này cho prefix matching
CREATE INDEX idx_student_documents_title ON student_documents(title);

-- Partial index cho active documents (tối ưu cho các query chỉ lấy active)
CREATE INDEX idx_student_documents_active ON student_documents(id, title, category_id, created_at) 
    WHERE status = 'ACTIVE';

-- Comments for student_documents
COMMENT ON TABLE student_documents IS 'Bảng lưu trữ các tài liệu dành cho học viên';
COMMENT ON COLUMN student_documents.id IS 'ID duy nhất của tài liệu';
COMMENT ON COLUMN student_documents.title IS 'Tiêu đề tài liệu';
COMMENT ON COLUMN student_documents.description IS 'Mô tả tài liệu';
COMMENT ON COLUMN student_documents.category_id IS 'ID của loại tài liệu';
COMMENT ON COLUMN student_documents.degree_level IS 'Cấp độ: MASTER (Thạc sĩ) hoặc DOCTORAL (Tiến sĩ)';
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

-- Indexes cho student_document_roles
-- UNIQUE constraint đã tự động tạo index cho (student_document_id, role)
-- Index riêng cho student_document_id (cho query findByStudentDocumentId)
CREATE INDEX idx_student_document_roles_document_id ON student_document_roles(student_document_id);

-- Index cho role (cho EXISTS subquery: WHERE student_document_id = ? AND role = ?)
-- Composite index này giúp tối ưu EXISTS subquery trong searchDocuments
CREATE INDEX idx_student_document_roles_role_document ON student_document_roles(role, student_document_id);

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

-- Indexes cho student_document_cohorts
-- UNIQUE constraint đã tự động tạo index cho (student_document_id, cohort)
-- Index riêng cho student_document_id (cho query findByStudentDocumentId)
CREATE INDEX idx_student_document_cohorts_document_id ON student_document_cohorts(student_document_id);

-- Index cho cohort (cho EXISTS subquery: WHERE student_document_id = ? AND cohort = ?)
-- Composite index này giúp tối ưu EXISTS subquery trong searchDocuments
CREATE INDEX idx_student_document_cohorts_cohort_document ON student_document_cohorts(cohort, student_document_id);

-- Comments for student_document_cohorts
COMMENT ON TABLE student_document_cohorts IS 'Bảng lưu trữ các khóa học được gán cho tài liệu học viên';
COMMENT ON COLUMN student_document_cohorts.id IS 'ID duy nhất của bản ghi';
COMMENT ON COLUMN student_document_cohorts.student_document_id IS 'ID của tài liệu học viên';
COMMENT ON COLUMN student_document_cohorts.cohort IS 'Khóa học (ví dụ: K1, K2, 2022-2024, etc.)';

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
CREATE INDEX idx_document_files_student_document_id ON document_files(student_document_id);
CREATE INDEX idx_document_files_bucket_object ON document_files(bucket_name, object_name);
CREATE INDEX idx_document_files_status ON document_files(status);

-- Comments for document_files
COMMENT ON TABLE document_files IS 'Bảng lưu trữ metadata file của tài liệu học viên, được lưu trên MinIO';
COMMENT ON COLUMN document_files.id IS 'ID duy nhất của file';
COMMENT ON COLUMN document_files.student_document_id IS 'ID tài liệu học viên liên kết (1-1)';
COMMENT ON COLUMN document_files.file_name IS 'Tên object (đường dẫn lưu trên MinIO)';
COMMENT ON COLUMN document_files.original_file_name IS 'Tên file gốc user upload';
COMMENT ON COLUMN document_files.content_type IS 'MIME type của file';
COMMENT ON COLUMN document_files.file_size IS 'Kích thước file (bytes)';
COMMENT ON COLUMN document_files.bucket_name IS 'Tên bucket MinIO';
COMMENT ON COLUMN document_files.object_name IS 'Tên object trong bucket (duy nhất)';
COMMENT ON COLUMN document_files.file_url IS 'URL truy cập trực tiếp file nếu cần';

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
-- Index Optimization Notes
-- =====================================================
-- 1. Composite indexes được sắp xếp theo thứ tự sử dụng trong WHERE clause
-- 2. Partial indexes giảm kích thước và tăng tốc độ cho các query filter theo status = ACTIVE
-- 3. UNIQUE constraints tự động tạo index, không cần tạo thêm composite index trùng lặp
-- 4. Indexes cho LIKE queries chỉ hiệu quả với prefix matching (LIKE 'prefix%')
-- 5. Full-text search (LIKE '%keyword%') không thể sử dụng index hiệu quả, cần xem xét GIN index hoặc full-text search
-- =====================================================
