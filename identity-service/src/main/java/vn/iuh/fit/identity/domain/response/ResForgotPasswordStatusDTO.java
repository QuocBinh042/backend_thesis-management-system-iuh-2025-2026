package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResForgotPasswordStatusDTO {
    private boolean verified;
    private boolean expired;
    private String message;
}





