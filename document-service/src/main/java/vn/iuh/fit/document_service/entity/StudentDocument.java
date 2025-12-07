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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

@Entity
@Table(name = "student_documents",
    indexes = {
        @Index(name = "idx_student_doc_template_type", columnList = "template_type"),
        @Index(name = "idx_student_doc_degree_level", columnList = "degree_level"),
        @Index(name = "idx_student_doc_master_track", columnList = "master_track")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StudentDocument extends BaseFileEntity {

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "template_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TemplateType templateType;

    @Column(name = "degree_level")
    @Enumerated(EnumType.STRING)
    private DegreeLevel degreeLevel;

    @ElementCollection
    @CollectionTable(name = "student_document_cohorts", joinColumns = @JoinColumn(name = "document_id"))
    @Column(name = "cohort_id")
    private List<String> cohortIds;

    @Column(name = "master_track")
    @Enumerated(EnumType.STRING)
    private MasterTrack masterTrack;

    @Column(name = "status", nullable = false)
    @lombok.Builder.Default
    private Boolean status = true;
}

