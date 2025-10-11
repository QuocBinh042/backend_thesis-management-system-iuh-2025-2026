package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.file.mappers.DocumentMapper;
import vn.iuh.fit.file.repositories.DocumentRepository;
import vn.iuh.fit.file.services.DocumentService;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {
        private final DocumentRepository documentRepository;
        private final DocumentMapper documentMapper;

}
