package vn.iuh.fit.document_service.entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "folder_hierarchy",
        indexes = {@Index(name = "idx_ancestor", columnList = "ancestor_id"),
                @Index(name = "idx_descendant", columnList = "descendant_id")})
@IdClass(FolderHierarchyId.class)
public class FolderHierarchy extends AuditableEntity {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ancestor_id", nullable = false)
    private Folder ancestor;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "descendant_id", nullable = false)
    private Folder descendant;

    @Column(name = "depth")
    private Integer depth;
}
