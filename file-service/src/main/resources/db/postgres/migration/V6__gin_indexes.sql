-- ========================
-- 1. GIN INDEXES FOR JSONB COLUMNS
-- ========================

-- documents.tags
CREATE INDEX IF NOT EXISTS idx_documents_tags_gin
ON documents USING gin (tags);

-- document_versions.metadata
CREATE INDEX IF NOT EXISTS idx_document_versions_metadata_gin
ON document_versions USING gin (metadata);
