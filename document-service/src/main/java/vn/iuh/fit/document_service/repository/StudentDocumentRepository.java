package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.StudentDocument;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.enums.MasterTrack;

@Repository
public interface StudentDocumentRepository
        extends JpaRepository<StudentDocument, UUID>, JpaSpecificationExecutor<StudentDocument> {

    Optional<StudentDocument> findById(UUID id);

    Page<StudentDocument> findByStatus(EntityStatus status, Pageable pageable);

    @Query("SELECT DISTINCT d FROM StudentDocument d " +
            "LEFT JOIN d.category c " +
            "LEFT JOIN d.roles dr " +
            "LEFT JOIN d.cohorts dc " +
            "WHERE (:keyword IS NULL OR :keyword = '' OR " +
            "LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR c.id = :categoryId) " +
            "AND (:status IS NULL OR d.status = :status) " +
            // "AND (:degreeLevel IS NULL OR d.degreeLevel = :degreeLevel) " + // Tạm thời comment out vì entity không còn field degreeLevel
            "AND (:cohortId IS NULL OR EXISTS (SELECT 1 FROM StudentDocumentCohort dc2 WHERE dc2.studentDocument = d AND dc2.cohort = :cohortId))")
    Page<StudentDocument> searchDocuments(
            @Param("keyword") String keyword,
            @Param("categoryId") UUID categoryId,
            @Param("status") EntityStatus status,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("cohortId") String cohortId,
            Pageable pageable);

    @Query("SELECT DISTINCT d FROM StudentDocument d " +
            "LEFT JOIN d.category c " +
            "LEFT JOIN d.roles dr " +
            "LEFT JOIN d.cohorts dc " +
            "WHERE d.status = :status " +
            "AND (:keyword IS NULL OR :keyword = '' OR " +
            "LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR c.id = :categoryId) " +
            // "AND (:degreeLevel IS NULL OR d.degreeLevel = :degreeLevel) " + // Tạm thời comment out vì entity không còn field degreeLevel
            "AND (:userRole IS NULL OR :userRole = '' OR EXISTS (SELECT 1 FROM StudentDocumentRole dr2 WHERE dr2.studentDocument = d AND dr2.role = :userRole)) " +
            "AND (:cohortId IS NULL OR :cohortId = '' OR EXISTS (SELECT 1 FROM StudentDocumentCohort dc2 WHERE dc2.studentDocument = d AND dc2.cohort = :cohortId) OR NOT EXISTS (SELECT 1 FROM StudentDocumentCohort dc3 WHERE dc3.studentDocument = d)) " +
            "AND (:userMasterTrack IS NULL OR d.masterTrack IS NULL OR d.masterTrack = :userMasterTrack)")
    Page<StudentDocument> searchDocumentsForStudent(
            @Param("keyword") String keyword,
            @Param("categoryId") UUID categoryId,
            @Param("status") EntityStatus status,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("userRole") String userRole,
            @Param("cohortId") String cohortId,
            @Param("userMasterTrack") MasterTrack userMasterTrack,
            Pageable pageable);

    List<StudentDocument> findByCategoryId(UUID categoryId);
}

