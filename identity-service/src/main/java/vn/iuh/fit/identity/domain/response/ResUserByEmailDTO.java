package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ResUserByEmailDTO {
    private String id;
    private String username;
    private String email;
    private String fullName;
}
