package vn.iuh.fit.notification_service.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import vn.iuh.fit.notification_service.enums.AudienceScope;

import java.io.IOException;

/**
 * Lenient deserializer to accept values like "USER" and map to AudienceScope.USER_LIST.
 */
public class AudienceScopeDeserializer extends JsonDeserializer<AudienceScope> {
    @Override
    public AudienceScope deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        return AudienceScope.parse(p.getValueAsString());
    }
}
