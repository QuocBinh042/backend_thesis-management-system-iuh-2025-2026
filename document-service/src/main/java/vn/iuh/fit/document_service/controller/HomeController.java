package vn.iuh.fit.document_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/home")
public class HomeController {
    @RequestMapping
    public String home() {
        return "Document Service is up and running...";
    }
}
