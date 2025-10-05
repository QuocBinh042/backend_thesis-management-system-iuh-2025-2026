-- ========================
-- 1. CREATE ENUM TYPES
-- ========================
CREATE TYPE visibility_enum AS ENUM ('PRIVATE', 'PUBLIC');
CREATE TYPE review_status_enum AS ENUM ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED');
CREATE TYPE virus_scan_status_enum AS ENUM ('PENDING', 'CLEAN', 'INFECTED');
CREATE TYPE lifecycle_state_enum AS ENUM ('CURRENT', 'REPLACED', 'DEPRECATED');
CREATE TYPE entity_type_enum AS ENUM ('DOCUMENT', 'VERSION', 'TEMPLATE', 'FOLDER');
CREATE TYPE principal_type_enum AS ENUM ('USER', 'ROLE', 'GROUP', 'PUBLIC');
CREATE TYPE action_enum AS ENUM ('VIEW', 'EDIT', 'UPLOAD', 'DOWNLOAD', 'SHARE');
CREATE TYPE watermark_type_enum AS ENUM ('TEXT', 'IMAGE');
CREATE TYPE position_enum AS ENUM ('CENTER', 'BOTTOM_RIGHT');
CREATE TYPE thumbnail_type_enum AS ENUM ('SMALL', 'MEDIUM', 'LARGE');
CREATE TYPE status AS ENUM ('ACTIVE', 'INACTIVE', 'DELETED', 'PENDING', 'APPROVED', 'REJECTED', 'ARCHIVED');
