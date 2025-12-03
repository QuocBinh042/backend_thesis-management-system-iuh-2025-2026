package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentTemplate;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.enums.TemplateType;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, UUID> {

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.status = :status ORDER BY dt.createdAt DESC")
    List<DocumentTemplate> findAllByStatus(@Param("status") EntityStatus status);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.templateType = :templateType AND dt.status = :status ORDER BY dt.createdAt DESC")
    List<DocumentTemplate> findAllByTemplateTypeAndStatus(
            @Param("templateType") TemplateType templateType,
            @Param("status") EntityStatus status);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.templateType = :templateType " +
           "AND dt.degreeLevel = :degreeLevel AND dt.status = :status")
    Optional<DocumentTemplate> findByTemplateTypeAndDegreeLevelAndStatus(
            @Param("templateType") TemplateType templateType,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("status") EntityStatus status);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.committeeType = :committeeType AND dt.status = :status")
    Optional<DocumentTemplate> findByCommitteeTypeAndStatus(
            @Param("committeeType") CommitteeType committeeType,
            @Param("status") EntityStatus status);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.committeeType = :committeeType " +
           "AND dt.degreeLevel = :degreeLevel AND dt.status = :status")
    Optional<DocumentTemplate> findByCommitteeTypeAndDegreeLevelAndStatus(
            @Param("committeeType") CommitteeType committeeType,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("status") EntityStatus status);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE " +
           "(:templateType IS NULL OR dt.templateType = :templateType) " +
           "AND (:committeeType IS NULL OR dt.committeeType = :committeeType) " +
           "AND (:degreeLevel IS NULL OR dt.degreeLevel = :degreeLevel) " +
           "AND dt.status = :status ORDER BY dt.createdAt DESC")
    List<DocumentTemplate> findAllByFilters(
            @Param("templateType") TemplateType templateType,
            @Param("committeeType") CommitteeType committeeType,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("status") EntityStatus status);

    boolean existsByTemplateTypeAndCommitteeTypeAndDegreeLevelAndStatus(
            TemplateType templateType,
            CommitteeType committeeType, 
            DegreeLevel degreeLevel, 
            EntityStatus status);

    boolean existsByTemplateTypeAndDegreeLevelAndStatusAndCommitteeTypeIsNull(
            TemplateType templateType,
            DegreeLevel degreeLevel,
            EntityStatus status);
}

