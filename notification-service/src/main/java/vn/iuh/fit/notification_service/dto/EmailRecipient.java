package vn.iuh.fit.notification_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailRecipient(
    @NotBlank @Email String email,
    @Size(max = 255) String name
) { }
