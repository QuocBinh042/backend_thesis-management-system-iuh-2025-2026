package vn.iuh.fit.document_service.services.Impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.mappers.DocumentTypeMapper;
import vn.iuh.fit.document_service.repository.DocumentTypeRepository;
import vn.iuh.fit.document_service.services.DocumentTypeService;

@Service
@RequiredArgsConstructor
public class DocumentTypeServiceImpl implements DocumentTypeService {
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentTypeMapper documentTypeMapper;
}
