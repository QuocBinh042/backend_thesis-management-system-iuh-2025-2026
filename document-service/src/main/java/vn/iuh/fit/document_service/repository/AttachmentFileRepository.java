package vn.iuh.fit.document_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.iuh.fit.document_service.entity.AttachmentFile;

import java.util.UUID;

public interface AttachmentFileRepository extends JpaRepository<AttachmentFile, UUID> {
}
