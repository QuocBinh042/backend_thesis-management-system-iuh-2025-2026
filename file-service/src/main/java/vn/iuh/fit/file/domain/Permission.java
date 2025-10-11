package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.EntityType;
import vn.iuh.fit.file.enums.PrincipalType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "permissions")
public class Permission extends AuditableEntity {
    @Id
    private UUID id;
    @Column(name = "document_id")
    private UUID documentId;
    @Column(name = "object_id")
    private UUID objectId;
    @Column(name = "entity_type")
    private EntityType entityType;
    @Column(name = "entity_id")
    private UUID entityId;
    @Column(name = "principal_type")
    @Enumerated(EnumType.STRING)
    private PrincipalType principalType;
    @Column(name = "principal_id")
    private UUID principalId;
    private JsonNode rights;
    @Column(name = "grantor_id")
    private String grantorId;
    private Instant grantedAt;
    private Instant expiredAt;
}
