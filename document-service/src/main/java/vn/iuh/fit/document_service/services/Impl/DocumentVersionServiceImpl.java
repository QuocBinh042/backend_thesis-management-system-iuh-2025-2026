package vn.iuh.fit.document_service.services.Impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.mappers.DocumentVersionMapper;
import vn.iuh.fit.document_service.repository.DocumentVersionRepository;
import vn.iuh.fit.document_service.services.DocumentVersionService;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentVersionServiceImpl implements DocumentVersionService {
    private final DocumentVersionRepository documentVersionRepository;

    private final DocumentVersionMapper documentVersionMapper;
}
