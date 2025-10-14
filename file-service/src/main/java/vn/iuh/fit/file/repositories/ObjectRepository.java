package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectRepository extends JpaRepository<vn.iuh.fit.file.domain.Object, UUID> {

}
