package vn.iuh.fit.file.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.file.services.ObjectService;

@RequestMapping("/api/v1/objects")
@RestController
@Slf4j
@RequiredArgsConstructor
public class ObjectController {
    private final ObjectService objectService;
}
