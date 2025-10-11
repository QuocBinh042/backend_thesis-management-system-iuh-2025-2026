package vn.iuh.fit.file.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.iuh.fit.file.mappers.FolderHierarchyMapper;
import vn.iuh.fit.file.mappers.FolderMapper;
import vn.iuh.fit.file.repositories.FolderHierarchyRepository;
import vn.iuh.fit.file.repositories.FolderRepository;
import vn.iuh.fit.file.services.FolderService;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {

        private final FolderRepository folderRepository;
        private final FolderHierarchyRepository folderHierarchyRepository;
        private final FolderMapper folderMapper;
        private final FolderHierarchyMapper folderHierarchyMapper;

}
