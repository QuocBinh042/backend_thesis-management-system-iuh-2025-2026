package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.StudentDocumentRole;

@Repository
public interface StudentDocumentRoleRepository extends JpaRepository<StudentDocumentRole, UUID> {

    List<StudentDocumentRole> findByStudentDocumentId(UUID studentDocumentId);

    void deleteByStudentDocumentId(UUID studentDocumentId);
}
















