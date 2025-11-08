package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.domain.registration.TopicHistory;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationUpdateResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicRegistrationServiceImpl implements TopicRegistrationService {
    private final TopicRepository topicRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;

    @Override
    @Transactional
    public TopicRegistrationCreateResponse createTopicRegistration(TopicRegistrationCreateRequest request) {
        log.info("[CREATE-TOPIC-REGISTRATION] studentId={}, title={}", request.getStudentId(), request.getTitle());

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(request.getStudentId());
        
        if (registrations.isEmpty()) {
            log.warn("[CREATE-TOPIC-REGISTRATION] No registration found for studentId={}", request.getStudentId());
            throw new ResourceNotFoundException("Student Registration", "studentId", request.getStudentId());
        }

        StudentRegistration registration = registrations.get(0);
        
        if (registration.getTopicId() != null && !registration.getTopicId().isEmpty()) {
            Topic existingTopic = topicRepository.findById(registration.getTopicId()).orElse(null);
            
            if (existingTopic != null && existingTopic.getStatus() != AssignmentStatus.REJECTED) {
                log.warn("[CREATE-TOPIC-REGISTRATION] Student already has a non-rejected topic, studentId={}, existingTopicId={}, status={}", 
                        request.getStudentId(), registration.getTopicId(), existingTopic.getStatus());
                throw new ValidationException("Bạn đã có đề tài đang chờ duyệt hoặc đã được duyệt");
            }
            
            if (existingTopic != null && existingTopic.getStatus() == AssignmentStatus.REJECTED) {
                log.info("[CREATE-TOPIC-REGISTRATION] Replacing rejected topic, studentId={}, oldTopicId={}", 
                        request.getStudentId(), existingTopic.getId());
            }
        }

        boolean isReRegistration = registration.getTopicId() != null && !registration.getTopicId().isEmpty();
        
        TopicHistory history = TopicHistory.builder()
                .action(ActionType.CREATED)
                .actorId(request.getStudentId())
                .note(isReRegistration ? "Đăng ký lại đề tài sau khi bị từ chối" : "Đăng ký đề tài mới")
                .createdAt(Instant.now())
                .build();

        List<TopicHistory> histories = new ArrayList<>();
        histories.add(history);

        Topic topic = Topic.builder()
                .title(request.getTitle())
                .titleEn(request.getTitleEn())
                .status(AssignmentStatus.PENDING)
                .histories(histories)
                .createdAt(Instant.now())
                .build();

        Topic savedTopic = topicRepository.save(topic);
        log.info("[CREATE-TOPIC-REGISTRATION] Created topic, topicId={}", savedTopic.getId());

        registration.setTopicId(savedTopic.getId());
        studentRegistrationRepository.save(registration);
        log.info("[CREATE-TOPIC-REGISTRATION] Assigned topic to student, studentId={}, topicId={}", 
                request.getStudentId(), savedTopic.getId());

        return TopicRegistrationCreateResponse.builder()
                .id(savedTopic.getId())
                .studentId(request.getStudentId())
                .title(savedTopic.getTitle())
                .registrationPeriodId(registration.getRegistrationPeriodId())
                .status(vn.fit.iuh.thesis_service.constants.enums.TopicStatus.PENDING)
                .registeredAt(savedTopic.getCreatedAt())
                .createdAt(savedTopic.getCreatedAt())
                .build();
    }

    @Override
    public List<TopicRegistrationCreateResponse> getTopicRegistrationById(String studentId) {
        log.info("[GET-TOPIC-REGISTRATION] studentId={}", studentId);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
        
        if (registrations.isEmpty()) {
            log.info("[GET-TOPIC-REGISTRATION] No registration found for studentId={}", studentId);
            return new ArrayList<>();
        }

        List<TopicRegistrationCreateResponse> responses = new ArrayList<>();
        
        for (StudentRegistration registration : registrations) {
            if (registration.getTopicId() != null && !registration.getTopicId().isEmpty()) {
                Topic topic = topicRepository.findById(registration.getTopicId()).orElse(null);
                
                if (topic != null) {
                    TopicRegistrationCreateResponse response = TopicRegistrationCreateResponse.builder()
                            .id(topic.getId())
                            .studentId(studentId)
                            .title(topic.getTitle())
                            .registrationPeriodId(registration.getRegistrationPeriodId())
                            .status(vn.fit.iuh.thesis_service.constants.enums.TopicStatus.PENDING)
                            .registeredAt(topic.getCreatedAt())
                            .createdAt(topic.getCreatedAt())
                            .build();
                    responses.add(response);
                }
            }
        }

        log.info("[GET-TOPIC-REGISTRATION] Found {} topic registrations for studentId={}", responses.size(), studentId);
        return responses;
    }

    @Override
    @Transactional
    public TopicRegistrationUpdateResponse updateTopicRegistration(TopicRegistrationUpdateRequest request) {
        log.info("[UPDATE-TOPIC-REGISTRATION] studentId={}, title={}", request.getStudentId(), request.getTitle());

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(request.getStudentId());
        
        if (registrations.isEmpty()) {
            log.warn("[UPDATE-TOPIC-REGISTRATION] No registration found for studentId={}", request.getStudentId());
            throw new ResourceNotFoundException("Student Registration", "studentId", request.getStudentId());
        }

        StudentRegistration registration = registrations.get(0);
        
        if (registration.getTopicId() == null || registration.getTopicId().isEmpty()) {
            log.warn("[UPDATE-TOPIC-REGISTRATION] No topic found for studentId={}", request.getStudentId());
            throw new ResourceNotFoundException("Topic", "studentId", request.getStudentId());
        }

        Topic topic = topicRepository.findById(registration.getTopicId())
                .orElseThrow(() -> new ResourceNotFoundException("Topic", "id", registration.getTopicId()));

        String oldTitle = request.getOldTitle() != null ? request.getOldTitle() : topic.getTitle();
        String oldTitleEn = request.getOldTitleEn() != null ? request.getOldTitleEn() : topic.getTitleEn();

        List<TopicHistory> histories = topic.getHistories() != null ? new ArrayList<>(topic.getHistories()) : new ArrayList<>();
        
        boolean shouldAddOldFields = false;
        if (!histories.isEmpty()) {
            TopicHistory lastHistory = histories.get(histories.size() - 1);
            if (lastHistory.getOldTitle() == null || lastHistory.getOldTitle().isEmpty() ||
                lastHistory.getOldTitleEn() == null || lastHistory.getOldTitleEn().isEmpty()) {
                lastHistory.setOldTitle(oldTitle);
                lastHistory.setOldTitleEn(oldTitleEn);
                shouldAddOldFields = true;
            }
        }
        
        // Nếu chưa thêm vào history entry cũ, tạo history entry mới
        if (!shouldAddOldFields) {
            TopicHistory history = TopicHistory.builder()
                    .action(ActionType.CREATED)
                    .actorId(request.getStudentId())
                    .oldTitle(oldTitle)
                    .oldTitleEn(oldTitleEn)
                    .note("Đăng ký lại đề tài sau khi bị từ chối")
                    .createdAt(Instant.now())
                    .build();
            histories.add(history);
        }

        // Update title và titleEn mới
        topic.setTitle(request.getTitle());
        topic.setTitleEn(request.getTitleEn());
        topic.setStatus(AssignmentStatus.PENDING);
        topic.setHistories(histories);

        Topic savedTopic = topicRepository.save(topic);
        log.info("[UPDATE-TOPIC-REGISTRATION] Updated topic, topicId={}, newTitle={}", savedTopic.getId(), savedTopic.getTitle());

        return TopicRegistrationUpdateResponse.builder()
                .id(savedTopic.getId())
                .studentId(request.getStudentId())
                .title(savedTopic.getTitle())
                .registrationPeriodId(registration.getRegistrationPeriodId())
                .status(vn.fit.iuh.thesis_service.constants.enums.TopicStatus.PENDING)
                .registeredAt(savedTopic.getCreatedAt())
                .createdAt(savedTopic.getCreatedAt())
                .build();
    }
}
