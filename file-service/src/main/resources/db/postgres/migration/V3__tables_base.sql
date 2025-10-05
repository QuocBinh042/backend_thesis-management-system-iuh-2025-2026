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
  "review_status" review_status_enum,
  "is_template" boolean,
  "retention_until" timestamptz,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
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
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "objects" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "minio_bucket" varchar,
  "minio_object_key" varchar,
  "object_hash" varchar UNIQUE,
  "size_bytes" bigint,
  "ref_count" int,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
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
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "folders" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "name" varchar,
  "parent_id" uuid,
  "owner_id" uuid,
  "visibility" visibility_enum,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "shared_links" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_version_id" uuid,
  "token_hash" varchar,
  "expires_at" timestamptz,
  "max_downloads" int,
  "download_count" int,
  "password_hash" varchar,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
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
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "document_types" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "code" varchar UNIQUE,
  "name" varchar,
  "description" text,
  "program_id" text,
  "status" varchar,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "recent_activity" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "user_id" uuid,
  "document_id" uuid,
  "action" action_enum,
  "performed_at" timestamptz,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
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
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);

CREATE TABLE "thumbnails" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "document_version_id" uuid,
  "thumbnail_type" thumbnail_type_enum,
  "object_id" uuid,
  "generated_at" timestamptz,
  "mime_type" varchar,
  "size_bytes" bigint,
  "status" status,
  "created_at" timestamptz,
  "created_by" uuid,
  "updated_at" timestamptz,
  "updated_by" uuid
);
