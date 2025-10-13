package vn.iuh.fit.document_service.services.Impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.mappers.ObjectMapper;
import vn.iuh.fit.document_service.repository.ObjectRepository;
import vn.iuh.fit.document_service.services.ObjectService;

@Service
@RequiredArgsConstructor
@Slf4j
public class ObjectServiceImpl implements ObjectService {
    private final ObjectRepository objectRepository;
    private final ObjectMapper objectMapper;
}
