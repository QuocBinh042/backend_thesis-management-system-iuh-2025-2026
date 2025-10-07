-- ========================
-- 3. FOREIGN KEYS
-- ========================
ALTER TABLE "documents" ADD FOREIGN KEY ("doc_type_id") REFERENCES "document_types" ("id");
ALTER TABLE "documents" ADD FOREIGN KEY ("current_version_id") REFERENCES "document_versions" ("id");
ALTER TABLE "documents" ADD FOREIGN KEY ("folder_id") REFERENCES "folders" ("id");
ALTER TABLE "document_versions" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
ALTER TABLE "document_versions" ADD FOREIGN KEY ("object_id") REFERENCES "objects" ("id");
ALTER TABLE "folders" ADD FOREIGN KEY ("parent_id") REFERENCES "folders" ("id");
-- ALTER TABLE "shared_links" ADD FOREIGN KEY ("document_version_id") REFERENCES "document_versions" ("id");
-- ALTER TABLE "recent_activity" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
-- ALTER TABLE "watermarks" ADD FOREIGN KEY ("document_id") REFERENCES "documents" ("id");
-- ALTER TABLE "thumbnails" ADD FOREIGN KEY ("document_version_id") REFERENCES "document_versions" ("id");
-- ALTER TABLE "thumbnails" ADD FOREIGN KEY ("object_id") REFERENCES "objects" ("id");
