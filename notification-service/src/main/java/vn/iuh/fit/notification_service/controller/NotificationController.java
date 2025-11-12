package vn.iuh.fit.notification_service.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.iuh.fit.notification_service.dto.EmailDispatchResponse;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.service.MailNotificationService;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final MailNotificationService mailNotificationService;

    @PostMapping("/emails")
    public ResponseEntity<EmailDispatchResponse> sendEmail(@Valid @RequestBody EmailSendRequest request) {
        String trackingId = mailNotificationService.sendEmail(request);
        EmailDispatchResponse response = new EmailDispatchResponse(trackingId, "QUEUED");
        return ResponseEntity.accepted().body(response);
    }
}
