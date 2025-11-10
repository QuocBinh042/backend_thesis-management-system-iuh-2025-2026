package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.document_type.request.DocumentTypeCreateRequest;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeCreateResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeDropDownResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeResponse;
import vn.iuh.fit.document_service.entity.DocumentType;
import vn.iuh.fit.document_service.mappers.DocumentTypeMapper;
import vn.iuh.fit.document_service.repository.DocumentTypeRepository;
import vn.iuh.fit.document_service.services.DocumentTypeService;

@Service
@RequiredArgsConstructor
public class DocumentTypeServiceImpl implements DocumentTypeService {
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentTypeMapper documentTypeMapper;

    @Override
    public DocumentTypeCreateResponse createDocumentType(DocumentTypeCreateRequest request) {

        DocumentType documentTypeEntity = documentTypeMapper.toEntity(request);

        DocumentType savedEntity = documentTypeRepository.save(documentTypeEntity);

        return documentTypeMapper.toCreateResponse(savedEntity);
    }

    @Override
    public Page<DocumentTypeResponse> getAllDocumentTypesPaged(Specification<DocumentType> spec, Pageable pageable) {
        Page<DocumentType> pageResult = documentTypeRepository.findAll(spec, pageable);
        return pageResult.map(documentTypeMapper::toResponse);
    }

    @Override
    public List<DocumentTypeResponse> getAllDocumentTypes(Specification<DocumentType> spec) {
        List<DocumentType> documentTypes = documentTypeRepository.findAll(spec);
        return documentTypes.stream()
                .map(documentTypeMapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentTypeResponse> getAllDocumentTypes() {
        List<DocumentType> documentTypes = documentTypeRepository.findAll();

        return documentTypes.stream()
                .map(documentTypeMapper::toResponse)
                .toList();
    }

    @Override
    public DocumentTypeResponse getDocumentTypeById(UUID id) {
        DocumentType documentType = documentTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DocumentType not found with id: " + id));
        return documentTypeMapper.toResponse(documentType);
    }

    @Override
    public void deleteDocumentTypeById(UUID id) {
        if (!documentTypeRepository.existsById(id)) {
            throw new RuntimeException("DocumentType not found with id: " + id);
        }
        documentTypeRepository.deleteById(id);
    }

    @Override
    public List<DocumentTypeDropDownResponse> getDocumentTypesForDropdown() {
        List<DocumentType> documentTypes = documentTypeRepository.findAll();
        return documentTypes.stream()
                .map(documentTypeMapper::toDropDownResponse)
                .toList();
    }

}
