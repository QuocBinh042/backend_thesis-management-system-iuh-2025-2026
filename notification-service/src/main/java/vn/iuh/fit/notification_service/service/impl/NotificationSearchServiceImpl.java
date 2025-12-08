package vn.iuh.fit.notification_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import vn.iuh.fit.notification_service.dto.NotificationPageResponse;
import vn.iuh.fit.notification_service.entity.Notification;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.enums.DegreeLevel;
import vn.iuh.fit.notification_service.mappers.NotificationMapper;
import vn.iuh.fit.notification_service.repository.NotificationRepository;
import vn.iuh.fit.notification_service.service.NotificationSearchService;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationSearchServiceImpl implements NotificationSearchService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse search(
            String searchText,
            NotificationCategory category,
            DocumentType documentType,
            AudienceType audienceType,
            String audienceId,
            String degreeLevel,
            String cohortId,
            Pageable pageable) {

        log.info("Searching notifications - audienceType: {}, audienceId: {}, degreeLevel: {}, cohortId: {}", 
                audienceType, audienceId, degreeLevel, cohortId);
        
        Specification<Notification> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (audienceType != null) {
                // Nếu audienceType là FACULTY và có audienceId, cần filter cả FACULTY và ALL_FACULTIES
                if (audienceType == AudienceType.FACULTY && StringUtils.hasText(audienceId)) {
                    predicates.add(cb.or(
                        // Notification gửi cho khoa cụ thể (audienceType = FACULTY và audienceId khớp)
                        cb.and(
                            cb.equal(root.get("audienceType"), AudienceType.FACULTY),
                            cb.equal(root.get("audienceId"), audienceId)
                        ),
                        // Notification gửi cho tất cả khoa (audienceType = ALL_FACULTIES)
                        cb.equal(root.get("audienceType"), AudienceType.ALL_FACULTIES)
                    ));
                } else if (audienceType == AudienceType.FACULTY) {
                    // Query cho FACULTY mà không có audienceId → lấy cả FACULTY và ALL_FACULTIES
                    predicates.add(cb.or(
                        cb.equal(root.get("audienceType"), AudienceType.FACULTY),
                        cb.equal(root.get("audienceType"), AudienceType.ALL_FACULTIES)
                    ));
                } else if (audienceType == AudienceType.USER) {
                    // Query cho USER → lấy cả USER và ALL_STUDENTS (summary notifications)
                    predicates.add(cb.or(
                        cb.equal(root.get("audienceType"), AudienceType.USER),
                        cb.equal(root.get("audienceType"), AudienceType.ALL_STUDENTS)
                    ));
                } else {
                    // Các trường hợp khác: filter đúng audienceType
                    predicates.add(cb.equal(root.get("audienceType"), audienceType));
                }
            } else {
                // Nếu không có audienceType filter, nhưng có audienceId → filter theo audienceId và GLOBAL
                if (StringUtils.hasText(audienceId)) {
                    predicates.add(cb.or(
                        cb.equal(root.get("audienceId"), audienceId),
                        cb.equal(root.get("audienceType"), AudienceType.GLOBAL)
                    ));
                }
            }

            // Logic cũ cho audienceId (nếu không xử lý ở trên)
            if (StringUtils.hasText(audienceId) && audienceType != null && audienceType != AudienceType.FACULTY) {
                // Chỉ áp dụng logic này nếu không phải là FACULTY (đã xử lý ở trên)
                predicates.add(cb.or(
                    cb.equal(root.get("audienceId"), audienceId),
                    cb.equal(root.get("audienceType"), AudienceType.GLOBAL)
                ));
            }

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (documentType != null) {
                predicates.add(cb.equal(root.get("documentType"), documentType));
            }

            if (StringUtils.hasText(degreeLevel)) {
                try {
                    DegreeLevel level = DegreeLevel.valueOf(degreeLevel.toUpperCase());
                    predicates.add(cb.equal(root.get("degreeLevel"), level));
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid degreeLevel value: {}", degreeLevel);
                }
            }

            if (StringUtils.hasText(cohortId)) {
                // Filter by cohortId in payload using PostgreSQL JSONB operator
                predicates.add(cb.equal(
                    cb.function("jsonb_extract_path_text", String.class, 
                        root.get("payload"), cb.literal("cohortId")),
                    cohortId
                ));
            }

            if (StringUtils.hasText(searchText)) {
                String searchPattern = "%" + searchText.toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), searchPattern),
                    cb.like(cb.lower(root.get("content")), searchPattern)
                ));
            }

            query.orderBy(cb.desc(root.get("createdAt")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Notification> page = notificationRepository.findAll(spec, pageable);

        return NotificationPageResponse.builder()
                .content(page.getContent().stream()
                        .map(notificationMapper::toResponse)
                        .collect(Collectors.toList()))
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .size(page.getSize())
                .number(page.getNumber())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}

