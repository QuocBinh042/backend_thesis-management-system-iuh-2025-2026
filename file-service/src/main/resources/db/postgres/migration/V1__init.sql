-- ========================
-- 1. CREATE ENUM TYPES
-- ========================
CREATE TYPE visibility_enum AS ENUM ('PRIVATE', 'PUBLIC');
CREATE TYPE status_enum AS ENUM ('ACTIVE', 'HIDDEN', 'ARCHIVED', 'DELETED');
CREATE TYPE review_status_enum AS ENUM ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED');
CREATE TYPE virus_scan_status_enum AS ENUM ('PENDING', 'CLEAN', 'INFECTED');
CREATE TYPE lifecycle_state_enum AS ENUM ('CURRENT', 'REPLACED', 'DEPRECATED');
CREATE TYPE entity_type_enum AS ENUM ('DOCUMENT', 'VERSION', 'TEMPLATE', 'FOLDER');
CREATE TYPE principal_type_enum AS ENUM ('USER', 'ROLE', 'GROUP', 'PUBLIC');
CREATE TYPE program_enum AS ENUM ('BACHELOR', 'MASTER', 'PHD');
CREATE TYPE action_enum AS ENUM ('VIEW', 'EDIT', 'UPLOAD', 'DOWNLOAD', 'SHARE');
CREATE TYPE watermark_type_enum AS ENUM ('TEXT', 'IMAGE');
CREATE TYPE position_enum AS ENUM ('CENTER', 'BOTTOM_RIGHT');
CREATE TYPE thumbnail_type_enum AS ENUM ('SMALL', 'MEDIUM', 'LARGE');


-- ========================
-- 2. CREATE TABLES
-- ========================

CREATE TABLE "documents" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "external_id" varchar UNIQUE,
  "title" varchar,
  "description" text,
  "owner_id" uuid,
  "doc_type_id" uuid,
  "current_version_id" uuid,
  "tags" jsonb,
  "folder_id" uuid,
  "faculty_code" varchar,
  "visibility" visibility_enum,
  "status" status_enum,
  "review_status" review_status_enum,
  "is_template" boolean,
  "retention_until" timestamptz,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "document_versions" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_id" uuid,
  "version_no" int,
  "object_id" uuid,
  "file_name" varchar,
  "mime_type" varchar,
  "size_bytes" bigint,
  "uploaded_by" uuid,
  "uploaded_at" timestamptz,
  "metadata" jsonb,
  "extract_text" text,
  "virus_scan_status" virus_scan_status_enum,
  "lifecycle_state" lifecycle_state_enum,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "objects" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "minio_bucket" varchar,
  "minio_object_key" varchar,
  "object_hash" varchar UNIQUE,
  "size_bytes" bigint,
  "ref_count" int,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "permissions" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "entity_type" entity_type_enum,
  "entity_id" uuid,
  "principal_type" principal_type_enum,
  "principal_id" uuid,
  "rights" jsonb,
  "grantor_id" uuid,
  "granted_at" timestamptz,
  "expires_at" timestamptz,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "folders" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "name" varchar,
  "parent_id" uuid,
  "owner_id" uuid,
  "visibility" visibility_enum,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "shared_links" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_version_id" uuid,
  "token_hash" varchar,
  "expires_at" timestamptz,
  "max_downloads" int,
  "download_count" int,
  "password_hash" varchar,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "audit_logs" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "entity_type" varchar,
  "entity_id" uuid,
  "action" varchar,
  "performed_by" uuid,
  "ip_address" varchar,
  "user_agent" varchar,
  "details" jsonb,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "document_types" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "code" varchar UNIQUE,
  "name" varchar,
  "description" text,
  "program" program_enum,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "recent_activity" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "user_id" uuid,
  "document_id" uuid,
  "action" action_enum,
  "performed_at" timestamptz,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "watermarks" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_id" uuid,
  "watermark_type" watermark_type_enum,
  "content" text,
  "position" position_enum,
  "opacity" float,
  "applied_at" timestamptz,
  "applied_by" uuid,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);

CREATE TABLE "thumbnails" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_version_id" uuid,
  "thumbnail_type" thumbnail_type_enum,
  "object_id" uuid,
  "generated_at" timestamptz,
  "mime_type" varchar,
  "size_bytes" bigint,
  "created_at" timestamptz,
  "create_by" uuid,
  "updated_at" timestamptz,
  "update_by" uuid
);


-- ========================
-- 3. FOREIGN KEYS
-- ========================
ALTER TABLE "documents" ADD FOREIGN KEY ("doc_type_id") REFERENCES "document_types" ("id");
ALTER TABLE "documents" ADD FOREIGN KEY ("current_version_id") REFERENCES "document_versions" ("id");
ALTER TABLE "documents" ADD FOREIGN KEY ("folder_id") REFERENCES "folders" ("id");
ALTER TABLE "document_versions" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
ALTER TABLE "document_versions" ADD FOREIGN KEY ("object_id") REFERENCES "objects" ("id");
ALTER TABLE "folders" ADD FOREIGN KEY ("parent_id") REFERENCES "folders" ("id");
ALTER TABLE "shared_links" ADD FOREIGN KEY ("document_version_id") REFERENCES "document_versions" ("id");
ALTER TABLE "recent_activity" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
ALTER TABLE "watermarks" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
ALTER TABLE "thumbnails" ADD FOREIGN KEY ("document_version_id") REFERENCES "document_versions" ("id");
ALTER TABLE "thumbnails" ADD FOREIGN KEY ("object_id") REFERENCES "objects" ("id");
