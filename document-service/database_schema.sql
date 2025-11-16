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

CREATE INDEX idx_document_categories_status ON document_categories(status);
CREATE INDEX idx_document_categories_created_at ON document_categories(created_at);
CREATE INDEX idx_document_categories_name ON document_categories(name);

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

CREATE INDEX idx_document_category_roles_category_id ON document_category_roles(category_id);
CREATE INDEX idx_document_category_roles_role ON document_category_roles(role);
CREATE INDEX idx_document_category_roles_category_role ON document_category_roles(category_id, role);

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

CREATE INDEX idx_student_documents_category_id ON student_documents(category_id);
CREATE INDEX idx_student_documents_status ON student_documents(status);
CREATE INDEX idx_student_documents_created_at ON student_documents(created_at);
CREATE INDEX idx_student_documents_title ON student_documents(title);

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

CREATE INDEX idx_student_document_roles_document_id ON student_document_roles(student_document_id);
CREATE INDEX idx_student_document_roles_role ON student_document_roles(role);
CREATE INDEX idx_student_document_roles_document_role ON student_document_roles(student_document_id, role);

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

CREATE INDEX idx_student_document_cohorts_document_id ON student_document_cohorts(student_document_id);
CREATE INDEX idx_student_document_cohorts_cohort ON student_document_cohorts(cohort);
CREATE INDEX idx_student_document_cohorts_document_cohort ON student_document_cohorts(student_document_id, cohort);
