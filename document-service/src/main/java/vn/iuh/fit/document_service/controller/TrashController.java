package vn.iuh.fit.document_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.trash.TrashResponse;
import vn.iuh.fit.document_service.services.TrashService;

@RestController
@RequestMapping("/api/v1/trash")
@RequiredArgsConstructor
@Slf4j
public class TrashController {

    private final TrashService trashService;

    @GetMapping
    public ResponseEntity<TrashResponse> getTrashContents() {
        log.info("Fetching trash contents");
        TrashResponse response = trashService.getTrashContents();
        return ResponseEntity.ok(response);
    }
}
