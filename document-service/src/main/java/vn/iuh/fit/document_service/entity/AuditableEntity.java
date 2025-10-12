package vn.iuh.fit.document_service.entity;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.EntityStatus;

@Table
@Getter
@Setter
public abstract class AuditableEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @CreatedBy
    @Column(name = "created_by")
    private UUID createdBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @LastModifiedBy
    @Column(name = "updated_by")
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