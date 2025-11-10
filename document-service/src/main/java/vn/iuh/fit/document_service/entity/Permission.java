package vn.iuh.fit.document_service.entity;

import com.fasterxml.jackson.databind.JsonNode;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.PrincipalType;

import java.time.Instant;
import java.util.UUID;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Permission.java
 * @date 10/12/2025 11:52 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "permissions")
@Entity

public class Permission extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "document_id")
    private UUID documentId;
    @Column(name = "object_id")
    private UUID objectId;
    @Column(name = "entity_type")
    @Enumerated(EnumType.STRING)
    private EntityType entityType;
    @Column(name = "entity_id")
    private UUID entityId;
    @Column(name = "principal_type")
    @Enumerated(EnumType.STRING)
    private PrincipalType principalType;
    @Column(name = "principal_id")
    private String principalId;
    @Type(JsonBinaryType.class)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rights", columnDefinition = "jsonb")
    private JsonNode rights;
    @Column(name = "grantor_id")
    private String grantorId;
    private Instant grantedAt;
    private Instant expiredAt;
    @Column(name = "share_token_id")
    private String shareTokenId;
    @Column(name = "link_created_at")
    private Instant linkCreatedAt;
    @Column(name = "link_revoked_at")
    private Instant linkRevokedAt;
}

