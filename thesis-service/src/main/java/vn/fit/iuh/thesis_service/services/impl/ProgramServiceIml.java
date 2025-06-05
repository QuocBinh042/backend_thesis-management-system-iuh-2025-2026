package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.mappers.ProgramMapper;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.services.ProgramService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramServiceIml.java
 * @date 6/4/2025 12:43 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProgramServiceIml implements ProgramService {
    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;

    @Override
    public List<ProgramResponse> getAllPrograms() {
        List<Program> programs = programRepository.findAll();
        return programs.stream()
                        .map(programMapper::toResponse)
                        .toList();
    }
}
