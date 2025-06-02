package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HomeController.java
 * @date 5/30/2025 12:09 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping( "/api/v1/thesis")
public class HomeController {

    @GetMapping()
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Welcome to the Thesis Management System API!");
    }
}
