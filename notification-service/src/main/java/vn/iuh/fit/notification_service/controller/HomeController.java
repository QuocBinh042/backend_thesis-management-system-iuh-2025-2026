package vn.iuh.fit.notification_service.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/v1/notifications")
public class HomeController {

    @GetMapping("/test")
    public String home() {
        return "Notification Service is running.";
    }
}
