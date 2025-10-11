package vn.iuh.fit.file.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.Folder;
import vn.iuh.fit.file.dtos.Folder.request.FolderCreateRequest;
import vn.iuh.fit.file.dtos.Folder.response.FolderCreateResponse;
import vn.iuh.fit.file.dtos.Folder.response.FolderDetailsSubResponse;
import vn.iuh.fit.file.services.FolderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
@Slf4j
public class FolderController {
    private final FolderService folderService;

}
