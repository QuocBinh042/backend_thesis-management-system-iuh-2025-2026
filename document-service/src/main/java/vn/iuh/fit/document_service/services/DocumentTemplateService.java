package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateCreateRequest;
import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_template.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.TemplateType;

public interface DocumentTemplateService {

    DocumentTemplateResponse create(DocumentTemplateCreateRequest request, MultipartFile file);

    DocumentTemplateResponse update(UUID id, DocumentTemplateUpdateRequest request, MultipartFile file);

    void delete(UUID id);

    DocumentTemplateResponse findById(UUID id);

    List<DocumentTemplateResponse> findAll();

    List<DocumentTemplateResponse> findByTemplateType(TemplateType templateType);

    List<DocumentTemplateResponse> findByFilters(TemplateType templateType, CommitteeType committeeType, DegreeLevel degreeLevel);

    DocumentTemplateResponse findByCommitteeType(CommitteeType committeeType);

    DocumentTemplateResponse findByCommitteeTypeAndDegreeLevel(CommitteeType committeeType, DegreeLevel degreeLevel);

    DocumentTemplateResponse findByTemplateTypeAndDegreeLevel(TemplateType templateType, DegreeLevel degreeLevel);

    byte[] downloadFile(UUID id);

    byte[] previewFile(UUID id);
}

