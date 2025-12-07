package vn.iuh.fit.document_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import vn.iuh.fit.document_service.enums.TemplateType;

@Entity
@Table(name = "document_templates", 
    indexes = {
        @Index(name = "idx_template_type", columnList = "template_type"),
        @Index(name = "idx_template_status", columnList = "status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DocumentTemplate extends BaseFileEntity {

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "template_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TemplateType templateType;

    @Column(name = "status", nullable = false)
    @lombok.Builder.Default
    private Boolean status = true;
}

