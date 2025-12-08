package vn.iuh.fit.notification_service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.iuh.fit.notification_service.entity.Notification;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID>, JpaSpecificationExecutor<Notification> {
    
    @Query("SELECT n FROM Notification n WHERE n.audienceType = :audienceType " +
           "AND cast(n.audienceId as string) = :audienceId " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByAudienceTypeAndAudienceIdOrderByCreatedAtDesc(
            @Param("audienceType") AudienceType audienceType,
            @Param("audienceId") String audienceId,
            Pageable pageable);
    
    Page<Notification> findByAudienceTypeOrderByCreatedAtDesc(
            AudienceType audienceType, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE " +
           "(" +
           "  (n.audienceType = :audienceType AND cast(n.audienceId as string) = :audienceId) " +
           "  OR (n.audienceType = 'GLOBAL') " +
           "  OR (:audienceType = 'FACULTY' AND n.audienceType = 'ALL_FACULTIES') " +
           ") " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByAudienceWithGlobal(
            @Param("audienceType") AudienceType audienceType,
            @Param("audienceId") String audienceId,
            Pageable pageable);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE " +
           "(" +
           "  (n.audienceType = :audienceType AND cast(n.audienceId as string) = :audienceId) " +
           "  OR (n.audienceType = 'GLOBAL') " +
           "  OR (:audienceType = 'FACULTY' AND n.audienceType = 'ALL_FACULTIES') " +
           ") " +
           "AND n.readAt IS NULL")
    long countByAudienceTypeAndAudienceIdAndReadAtIsNull(
            @Param("audienceType") AudienceType audienceType,
            @Param("audienceId") String audienceId);
    
    long countByAudienceTypeAndReadAtIsNull(AudienceType audienceType);
    
    List<Notification> findByCategoryAndCreatedAtAfter(
            NotificationCategory category, Instant after);
    
    @Query("SELECT n FROM Notification n WHERE n.audienceType = :audienceType " +
           "AND cast(n.audienceId as string) IN :audienceIds " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByAudienceTypeAndAudienceIds(
            @Param("audienceType") AudienceType audienceType,
            @Param("audienceIds") List<String> audienceIds,
            Pageable pageable);
}
