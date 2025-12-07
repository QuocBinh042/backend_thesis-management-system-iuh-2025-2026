package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import vn.iuh.fit.document_service.dtos.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

public interface StudentDocumentService {

    StudentDocumentResponse create(String metadataJson, MultipartFile file);

    StudentDocumentResponse update(UUID id, String metadataJson, MultipartFile file);

    void delete(UUID id);

    StudentDocumentResponse findById(UUID id);

    List<StudentDocumentResponse> findAll();

    List<StudentDocumentResponse> findByTemplateType(TemplateType templateType);

    List<StudentDocumentResponse> findByDegreeLevel(DegreeLevel degreeLevel);

    List<StudentDocumentResponse> findByDegreeLevelAndMasterTrack(DegreeLevel degreeLevel, MasterTrack masterTrack);

    List<StudentDocumentResponse> findByTemplateTypeAndDegreeLevel(TemplateType templateType, DegreeLevel degreeLevel);

    byte[] downloadFile(UUID id);

    byte[] previewFile(UUID id);

    String getContentType(UUID id);
}

