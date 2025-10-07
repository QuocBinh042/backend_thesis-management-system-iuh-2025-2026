package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.file.mappers.DocumentVersionMapper;
import vn.iuh.fit.file.repositories.DocumentVersionRepository;
import vn.iuh.fit.file.services.DocumentVersionService;

@Service
@RequiredArgsConstructor
public class DocumentVersionServiceImpl implements DocumentVersionService {
    private final DocumentVersionRepository documentVersionRepository;
    private final DocumentVersionMapper documentVersionMapper;
}
