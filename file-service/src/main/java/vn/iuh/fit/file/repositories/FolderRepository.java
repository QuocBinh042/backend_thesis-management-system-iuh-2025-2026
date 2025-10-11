package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.file.domain.Folder;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {

}
