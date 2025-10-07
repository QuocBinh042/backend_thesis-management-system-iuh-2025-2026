package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import com.fasterxml.jackson.databind.JsonNode;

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
@Table("permissions")
public class Permission extends AuditableEntity {
    @Id
    private UUID id;
    @Column("document_id")
    private UUID documentId;
    @Column("object_id")
    private UUID objectId;
    @Column("entity_type")
    private EntityType entityType;
    @Column("entity_id")
    private UUID entityId;
    @Column("principal_type")
    private PrincipalType principalType;
    @Column("principal_id")
    private UUID principalId;
    private JsonNode rights;
    @Column("grantor_id")
    private String grantorId;
    private Instant grantedAt;
    private Instant expiredAt;
}
