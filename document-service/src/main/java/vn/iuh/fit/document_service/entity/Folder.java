package vn.iuh.fit.document_service.entity;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.FolderType;
import vn.iuh.fit.document_service.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "folders", uniqueConstraints = @UniqueConstraint(name = "unique_parent_name", columnNames = { "parent_id",
        "name" }))
public class Folder extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Folder parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Folder> children;

    @Column(name = "owner_id")
    private String ownerId;

    @Column(name = "inherit_permissions")
    @Builder.Default
    private Boolean inheritPermissions = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "folder_type")
    @Builder.Default
    private FolderType folderType = FolderType.NORMAL;

    @Column(name = "doc_count")
    @Builder.Default
    private Integer docCount = 0;

    @Column(name = "total_size_bytes")
    @Builder.Default
    private Long size = 0L;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private VisibilityType visibility = VisibilityType.PRIVATE;

    @OneToMany(mappedBy = "ancestor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FolderHierarchy> descendants;

    @OneToMany(mappedBy = "descendant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FolderHierarchy> ancestors;

    @OneToMany(mappedBy = "folder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents;
}
