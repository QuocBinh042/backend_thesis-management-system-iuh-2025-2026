package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentTemplate;
import vn.iuh.fit.document_service.enums.TemplateType;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, UUID> {

    @Query("SELECT dt FROM DocumentTemplate dt")
    List<DocumentTemplate> findAll();

    @Query("SELECT dt FROM DocumentTemplate dt WHERE dt.templateType = :templateType")
    List<DocumentTemplate> findAllByTemplateType(@Param("templateType") TemplateType templateType);
}

