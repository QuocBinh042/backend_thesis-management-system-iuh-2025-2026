package vn.iuh.fit.document_service.services.Impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.mappers.FolderMapper;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.services.FolderService;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {
    private final FolderRepository folderRepository;
    private final FolderMapper folderMapper;
}
