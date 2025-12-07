package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.StudentDocument;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

@Repository
public interface StudentDocumentRepository extends JpaRepository<StudentDocument, UUID> {

    @Query("SELECT sd FROM StudentDocument sd")
    List<StudentDocument> findAll();

    @Query("SELECT sd FROM StudentDocument sd WHERE sd.degreeLevel = :degreeLevel")
    List<StudentDocument> findByDegreeLevel(@Param("degreeLevel") DegreeLevel degreeLevel);

    @Query("SELECT sd FROM StudentDocument sd WHERE sd.degreeLevel = :degreeLevel AND sd.masterTrack = :masterTrack")
    List<StudentDocument> findByDegreeLevelAndMasterTrack(
            @Param("degreeLevel") DegreeLevel degreeLevel,
            @Param("masterTrack") MasterTrack masterTrack);

    @Query("SELECT sd FROM StudentDocument sd WHERE sd.templateType = :templateType")
    List<StudentDocument> findByTemplateType(@Param("templateType") TemplateType templateType);

    @Query("SELECT sd FROM StudentDocument sd WHERE sd.templateType = :templateType AND sd.degreeLevel = :degreeLevel")
    List<StudentDocument> findByTemplateTypeAndDegreeLevel(
            @Param("templateType") TemplateType templateType,
            @Param("degreeLevel") DegreeLevel degreeLevel);
}

