package vn.fit.iuh.thesis_service.domain.committee;

import lombok.Builder;
import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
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
 * @file CommitteeRulesByStage.java
 * @date 6/4/2025 12:11 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
public class CommitteeRulesByStage {
    @Field(name = "rules_by_stage")
    @Builder.Default
    @JsonDeserialize(using = LinkedHashMapDeserializer.class)
    private Map<StageKey, CommitteeRules> rulesByStage = new LinkedHashMap<>();

    public static class LinkedHashMapDeserializer extends JsonDeserializer<Map<StageKey, CommitteeRules>> {
        @Override
        public Map<StageKey, CommitteeRules> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            Map<StageKey, CommitteeRules> temp = new LinkedHashMap<>();
            JsonNode node = p.getCodec().readTree(p);
            if (node != null && node.isObject()) {
                node.fields().forEachRemaining(entry -> {
                    StageKey key = StageKey.valueOf(entry.getKey());
                    try {
                        CommitteeRules value = p.getCodec().treeToValue(entry.getValue(), CommitteeRules.class);
                        temp.put(key, value);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            // Đảm bảo thứ tự theo thứ tự khai báo trong enum StageKey
            Map<StageKey, CommitteeRules> ordered = new LinkedHashMap<>();
            for (StageKey stageKey : StageKey.values()) {
                if (temp.containsKey(stageKey)) {
                    ordered.put(stageKey, temp.get(stageKey));
                }
            }
            return ordered;
        }
    }
}
