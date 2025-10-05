package vn.iuh.fit.file.domain;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table("document_types")
public class DocumentType extends AuditableEntity {
    @Id
    private UUID id;
    private String name;
    private String code;
    private String description;
    @Column("program_id")
    private String programId;
}
