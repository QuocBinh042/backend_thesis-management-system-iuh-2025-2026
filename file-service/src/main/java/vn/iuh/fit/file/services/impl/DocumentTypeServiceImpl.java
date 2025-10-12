package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import vn.iuh.fit.file.mappers.DocumentTypeMapper;
import vn.iuh.fit.file.repositories.DocumentTypeRepository;
import vn.iuh.fit.file.services.DocumentTypeService;
import vn.iuh.fit.file.services.grpc.client.ProgramGrpcClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentTypeServiceImpl implements DocumentTypeService {
        private final DocumentTypeRepository documentTypeRepository;
        private final DocumentTypeMapper documentTypeMapper;
        private final ProgramGrpcClient programGrpcClient;
        private final DocumentTypeMapper mapper;

}
