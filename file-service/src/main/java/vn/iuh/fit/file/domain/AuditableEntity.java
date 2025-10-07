package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.simpleframework.xml.core.Persist;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.Setter;
import vn.iuh.fit.file.enums.EntityStatus;

@Table
@Getter
@Setter
public abstract class AuditableEntity {

    @CreatedDate
    @Column("created_at")
    private Instant createdAt;

    @CreatedBy
    @Column("created_by")
    private UUID createdBy;

    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    @LastModifiedBy
    @Column("updated_by")
    private UUID updatedBy;

    private Instant deletedAt;
    private UUID deletedBy;

    private EntityStatus status = EntityStatus.ACTIVE;

    public boolean isDeleted() {
        return this.status == EntityStatus.DELETED;
    }

    public void markAsDeleted(UUID userId) {
        this.status = EntityStatus.DELETED;
        this.deletedAt = Instant.now();
        this.deletedBy = userId;
    }

}