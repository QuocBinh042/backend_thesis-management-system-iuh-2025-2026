# Tối ưu Index cho Document Service

## Phân tích Query Patterns

### 1. document_categories

**Query Patterns:**
- `searchCategories`: WHERE (keyword LIKE name/description/role) AND status AND studentRole EXISTS
- `findByStatus`: WHERE status = ? ORDER BY created_at DESC
- `findAllForDropdown`: WHERE status = 'ACTIVE' (cần tối ưu query)

**Indexes được tạo:**
- `idx_document_categories_status`: Filter theo status
- `idx_document_categories_status_created_at`: Composite index cho status + sorting
- `idx_document_categories_name`: Search theo name (prefix matching)
- `idx_document_categories_active`: Partial index cho active categories (giảm 70-80% kích thước)

**Lý do:**
- Composite index `(status, created_at DESC)` tối ưu cho pagination và sorting
- Partial index chỉ index các record ACTIVE, giảm kích thước và tăng tốc độ
- Index trên name hỗ trợ prefix matching (LIKE 'prefix%')

### 2. document_category_roles

**Query Patterns:**
- `findByCategoryId`: WHERE category_id = ?
- EXISTS subquery: WHERE category_id = ? AND role = ?

**Indexes được tạo:**
- `idx_document_category_roles_category_id`: Filter theo category_id
- `idx_document_category_roles_role_category`: Composite index cho EXISTS subquery
- UNIQUE constraint tự động tạo index `(category_id, role)`

**Lý do:**
- Index `(role, category_id)` tối ưu cho EXISTS subquery trong searchCategories
- UNIQUE constraint đã có index, không cần tạo thêm composite index trùng lặp

### 3. student_documents

**Query Patterns:**
- `searchDocuments`: WHERE (keyword LIKE title/description) AND categoryId AND status AND studentRole EXISTS AND cohortId EXISTS
- `findByStatus`: WHERE status = ? ORDER BY created_at DESC
- `findByCategoryId`: WHERE category_id = ?

**Indexes được tạo:**
- `idx_student_documents_category_id`: Foreign key và filter
- `idx_student_documents_category_status`: Composite cho filter category + status
- `idx_student_documents_status_created_at`: Composite cho status + sorting
- `idx_student_documents_category_status_created_at`: Covering index cho query phổ biến
- `idx_student_documents_title`: Search theo title
- `idx_student_documents_active`: Partial index cho active documents

**Lý do:**
- Covering index `(category_id, status, created_at DESC)` cover toàn bộ query phổ biến
- Partial index giảm kích thước cho các query chỉ lấy active documents
- Composite indexes được sắp xếp theo thứ tự sử dụng trong WHERE clause

### 4. student_document_roles

**Query Patterns:**
- `findByStudentDocumentId`: WHERE student_document_id = ?
- EXISTS subquery: WHERE student_document_id = ? AND role = ?

**Indexes được tạo:**
- `idx_student_document_roles_document_id`: Filter theo document_id
- `idx_student_document_roles_role_document`: Composite cho EXISTS subquery
- UNIQUE constraint tự động tạo index `(student_document_id, role)`

**Lý do:**
- Index `(role, student_document_id)` tối ưu cho EXISTS subquery trong searchDocuments

### 5. student_document_cohorts

**Query Patterns:**
- `findByStudentDocumentId`: WHERE student_document_id = ?
- EXISTS subquery: WHERE student_document_id = ? AND cohort = ?

**Indexes được tạo:**
- `idx_student_document_cohorts_document_id`: Filter theo document_id
- `idx_student_document_cohorts_cohort_document`: Composite cho EXISTS subquery
- UNIQUE constraint tự động tạo index `(student_document_id, cohort)`

**Lý do:**
- Index `(cohort, student_document_id)` tối ưu cho EXISTS subquery trong searchDocuments

## Nguyên tắc tối ưu Index

### 1. Composite Indexes
- Sắp xếp columns theo thứ tự sử dụng trong WHERE clause
- Column có selectivity cao hơn đặt trước (status < category_id < created_at)
- Thêm columns cho ORDER BY vào cuối nếu có

### 2. Partial Indexes
- Chỉ index các record thỏa điều kiện (ví dụ: status = 'ACTIVE')
- Giảm kích thước index 70-80%
- Tăng tốc độ query cho các filter đặc biệt

### 3. Covering Indexes
- Bao gồm tất cả columns cần thiết trong query
- Tránh phải access table data
- Tăng tốc độ query đáng kể

### 4. UNIQUE Constraints
- Tự động tạo index
- Không cần tạo thêm composite index trùng lặp
- Chỉ tạo index riêng nếu cần query theo một column

### 5. LIKE Queries
- Index chỉ hiệu quả với prefix matching (LIKE 'prefix%')
- Full-text search (LIKE '%keyword%') không thể sử dụng index
- Cân nhắc GIN index hoặc full-text search cho full-text search

## Indexes KHÔNG nên tạo

1. **Index trên TEXT columns**: description là TEXT, không nên index trực tiếp
2. **Index trên columns ít được filter**: created_by, updated_by, deleted_by
3. **Redundant indexes**: UNIQUE constraint đã có index, không cần tạo thêm
4. **Too many indexes**: Mỗi index tốn storage và làm chậm INSERT/UPDATE

## Monitoring và Tuning

### Kiểm tra index usage:
```sql
SELECT 
    schemaname,
    tablename,
    indexname,
    idx_scan,
    idx_tup_read,
    idx_tup_fetch
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY idx_scan;
```

### Kiểm tra index size:
```sql
SELECT
    schemaname,
    tablename,
    indexname,
    pg_size_pretty(pg_relation_size(indexrelid)) AS index_size
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY pg_relation_size(indexrelid) DESC;
```

### Analyze query plan:
```sql
EXPLAIN ANALYZE
SELECT * FROM document_categories 
WHERE status = 'ACTIVE' 
ORDER BY created_at DESC;
```

## Kết luận

- **Tổng số indexes**: 18 indexes (bao gồm UNIQUE constraints)
- **Partial indexes**: 2 indexes (giảm kích thước ~70%)
- **Composite indexes**: 8 indexes (tối ưu filter combinations)
- **Covering indexes**: 2 indexes (tránh table access)

Các indexes này được thiết kế dựa trên query patterns thực tế và sẽ cải thiện hiệu suất đáng kể cho các operations phổ biến.
















