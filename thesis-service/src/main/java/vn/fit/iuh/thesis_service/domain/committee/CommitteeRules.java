package vn.fit.iuh.thesis_service.domain.committee;

import lombok.Builder;
import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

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
    @JsonDeserialize(using = LinkedHashMapCommitteeRoleDeserializer.class)
    private Map<CommitteeRole, CommitteeRoleRule> rolesPattern;
    private String note;
    private String label;

    public static class LinkedHashMapCommitteeRoleDeserializer extends JsonDeserializer<Map<CommitteeRole, CommitteeRoleRule>> {
        @Override
        public Map<CommitteeRole, CommitteeRoleRule> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            Map<CommitteeRole, CommitteeRoleRule> temp = new LinkedHashMap<>();
            JsonNode node = p.getCodec().readTree(p);
            if (node != null && node.isObject()) {
                node.fields().forEachRemaining(entry -> {
                    CommitteeRole key = CommitteeRole.valueOf(entry.getKey());
                    try {
                        CommitteeRoleRule value = p.getCodec().treeToValue(entry.getValue(), CommitteeRoleRule.class);
                        temp.put(key, value);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            // Đảm bảo thứ tự theo thứ tự khai báo trong enum CommitteeRole
            Map<CommitteeRole, CommitteeRoleRule> ordered = new LinkedHashMap<>();
            for (CommitteeRole role : CommitteeRole.values()) {
                if (temp.containsKey(role)) {
                    ordered.put(role, temp.get(role));
                }
            }
            return ordered;
        }
    }
}
