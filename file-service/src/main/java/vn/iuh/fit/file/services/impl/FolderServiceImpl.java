package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.file.mappers.FolderMapper;
import vn.iuh.fit.file.repositories.FolderRepository;
import vn.iuh.fit.file.services.FolderService;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {
    private final FolderRepository folderRepository;
    private final FolderMapper folderMapper;
}
