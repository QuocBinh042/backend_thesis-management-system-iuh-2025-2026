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
import vn.iuh.fit.file.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table("folders")
public class Folder extends AuditableEntity {
    @Id
    private UUID id;
    private String name;
    @Column("parent_id")
    private UUID parentId;
    @Column("owner_id")
    private UUID ownerId;
    private VisibilityType visibility;
    @Column("path")
    private String path;
}
