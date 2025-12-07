package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import vn.iuh.fit.document_service.dtos.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.enums.TemplateType;

public interface DocumentTemplateService {

    DocumentTemplateResponse create(String metadataJson, MultipartFile file);

    DocumentTemplateResponse update(UUID id, String metadataJson, MultipartFile file);

    void delete(UUID id);

    DocumentTemplateResponse findById(UUID id);

    List<DocumentTemplateResponse> findAll();

    List<DocumentTemplateResponse> findByTemplateType(TemplateType templateType);

    byte[] downloadFile(UUID id);

    byte[] previewFile(UUID id);

    String getContentType(UUID id);
}

