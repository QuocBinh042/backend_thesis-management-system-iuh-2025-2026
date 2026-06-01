INSERT INTO document_types (code, name, description, program_id, status)
VALUES
('DOC-MASTER-RES-001', 'Master Research Proposal', 'Proposal document for Master''s Research track.', '6871d3dab1f47f474fb18be6', 'ACTIVE'),
('DOC-MASTER-RES-002', 'Master Research Final Thesis', 'Final thesis document for Master''s Research track.', '6871d3dab1f47f474fb18be6', 'ACTIVE'),
('DOC-MASTER-APP-001', 'Master Application Project', 'Document for Master''s Application/Industry track.', '6871d3dab1f47f474fb18be7', 'ACTIVE'),
('DOC-PHD-001', 'PhD Research Proposal', 'Research proposal document for PhD students.', '6871d3dab1f47f474fb18be8', 'ACTIVE');

INSERT INTO folders (id, name, parent_id, owner_id, visibility, path)
VALUES
('b4c6f9a6-4f9f-434d-a99f-8048a0f846e1', 'Root Folder', NULL, '686783ad-9292-053b-5f04-2cc000000001', 'PRIVATE', '/');

-- 🟡 Subfolder under Root Folder
INSERT INTO folders (id, name, parent_id, owner_id, visibility, path)
VALUES
('d1e8f9a6-4f9f-434d-a99f-8048a0f12345', 'Shared Folder', 'b4c6f9a6-4f9f-434d-a99f-8048a0f846e1', '686783ad-9292-053b-5f04-2cc000000001', 'PROTECTED', '/Root Folder/Shared Folder');

-- 🔵 Subfolder under Shared Folder
INSERT INTO folders (id, name, parent_id, owner_id, visibility, path)
VALUES
('a7b8c9d1-4f9f-434d-a99f-8048a0fab111', 'Team Documents', 'd1e8f9a6-4f9f-434d-a99f-8048a0f12345', '686783ad-9292-053b-5f04-2cc000000001', 'PROTECTED', '/Root Folder/Shared Folder/Team Documents');

-- 🟣 Another folder under Root Folder
INSERT INTO folders (id, name, parent_id, owner_id, visibility, path)
VALUES
('e2f9a6a6-4f9f-434d-a99f-8048a0f67890', 'Public Folder', 'b4c6f9a6-4f9f-434d-a99f-8048a0f846e1', '686783ad-9292-053b-5f04-2cc000000001', 'PUBLIC', '/Root Folder/Public Folder');

-- 🟠 Child of Public Folder
INSERT INTO folders (id, name, parent_id, owner_id, visibility, path)
VALUES
('f3a4b5c6-4f9f-434d-a99f-8048a0f22222', 'Public Reports', 'e2f9a6a6-4f9f-434d-a99f-8048a0f67890', '686783ad-9292-053b-5f04-2cc000000001', 'PUBLIC', '/Root Folder/Public Folder/Public Reports');



-- Root Folder (PRIVATE)
-- ├── Shared Folder (PROTECTED)
-- │   └── Team Documents (PROTECTED)
-- └── Public Folder (PUBLIC)
--     └── Public Reports (PUBLIC)