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
import vn.iuh.fit.document_service.enums.TemplateType;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, UUID> {

    @Query("SELECT dt FROM DocumentTemplate dt")
    List<DocumentTemplate> findAll();

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.templateType = :templateType")
    List<DocumentTemplate> findAllByTemplateType(@Param("templateType") TemplateType templateType);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.templateType = :templateType " +
           "AND dt.degreeLevel = :degreeLevel")
    Optional<DocumentTemplate> findByTemplateTypeAndDegreeLevel(
            @Param("templateType") TemplateType templateType,
            @Param("degreeLevel") DegreeLevel degreeLevel);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.committeeType = :committeeType")
    Optional<DocumentTemplate> findByCommitteeType(@Param("committeeType") CommitteeType committeeType);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.committeeType = :committeeType " +
           "AND dt.degreeLevel = :degreeLevel")
    Optional<DocumentTemplate> findByCommitteeTypeAndDegreeLevel(
            @Param("committeeType") CommitteeType committeeType,
            @Param("degreeLevel") DegreeLevel degreeLevel);

    @Query("SELECT dt FROM DocumentTemplate dt WHERE " +
           "(:templateType IS NULL OR dt.templateType = :templateType) " +
           "AND (:committeeType IS NULL OR dt.committeeType = :committeeType) " +
           "AND (:degreeLevel IS NULL OR dt.degreeLevel = :degreeLevel OR dt.degreeLevel IS NULL) " +
           "AND (:cohortId IS NULL OR :cohortId MEMBER OF dt.cohortIds OR dt.cohortIds IS EMPTY)")
    List<DocumentTemplate> findAllByFilters(
            @Param("templateType") TemplateType templateType,
            @Param("committeeType") CommitteeType committeeType,
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("cohortId") String cohortId);

    boolean existsByTemplateTypeAndCommitteeTypeAndDegreeLevel(
            TemplateType templateType,
            CommitteeType committeeType, 
            DegreeLevel degreeLevel);

    boolean existsByTemplateTypeAndDegreeLevelAndCommitteeTypeIsNull(
            TemplateType templateType,
            DegreeLevel degreeLevel);
}

