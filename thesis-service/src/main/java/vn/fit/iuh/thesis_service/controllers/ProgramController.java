package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.services.ProgramService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramController.java
 * @date 6/4/2025 12:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequestMapping ("/api/v1/programs")
@RequiredArgsConstructor
public class ProgramController {
    private final ProgramService programService;

    @GetMapping
    public List<ProgramResponse> getAllPrograms() {
        List<ProgramResponse> data = programService.getAllPrograms();
        log.info("getAllPrograms: {}", data.size());
        return data;
    }

}
