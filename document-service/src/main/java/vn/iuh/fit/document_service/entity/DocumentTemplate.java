package vn.iuh.fit.document_service.entity;

import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

@Entity
@Table(name = "document_templates", 
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"template_type", "committee_type", "degree_level"})
    },
    indexes = {
        @Index(name = "idx_template_type", columnList = "template_type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DocumentTemplate extends BaseFileEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "template_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TemplateType templateType;

    @Column(name = "committee_type")
    @Enumerated(EnumType.STRING)
    private CommitteeType committeeType;

    @Column(name = "degree_level")
    @Enumerated(EnumType.STRING)
    private DegreeLevel degreeLevel;

    @ElementCollection
    @CollectionTable(name = "document_template_cohorts", joinColumns = @JoinColumn(name = "template_id"))
    @Column(name = "cohort_id")
    private List<String> cohortIds;

    @Column(name = "master_track")
    @Enumerated(EnumType.STRING)
    private MasterTrack masterTrack;
}

