package vn.fit.iuh.thesis_service.domain.value;

import lombok.Builder;
import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import org.springframework.data.mongodb.core.mapping.Field;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRules.java
 * @date 6/4/2025 12:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder

public class CommitteeRules {
    @Field(name = "min_members")
    private int minMembers;
    @Field(name = "max_members")
    private int maxMembers;
    @Field(name = "external_required_overall")
    private boolean externalRequiredOverall;
    @Field(name = "roles_pattern")
    private Map<CommitteeRole, CommitteeRoleRule> rolesPattern;
    private String note;
}
