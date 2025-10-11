package vn.iuh.fit.file.domain;

import java.util.UUID;

import org.springframework.data.annotation.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "folder_hierarchy")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FolderHierarchy extends AuditableEntity {
    @Column(name = "ancestor_id")
    private UUID ancestorId;

    @Column(name = "descendant_id")
    private UUID descendantId;
    @Column(name = "depth")
    private Integer depth;
}
