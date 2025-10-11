package vn.iuh.fit.file.domain;

import java.util.UUID;

import org.springframework.data.annotation.Id;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "folders")
public class Folder extends AuditableEntity {
    @Id
    private UUID id;
    private String name;
    @Column(name = "parent_id")
    private UUID parentId;
    @Column(name = "owner_id")
    private String ownerId;
    @Builder.Default
    @Column(name = "visibility")
    @Enumerated(EnumType.STRING)
    private VisibilityType visibility = VisibilityType.PRIVATE;
}
