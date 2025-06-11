package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.Topic;
import vn.fit.iuh.thesis_service.repositories.TopicRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicInitializer.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TopicInitializer {

    private final TopicRepository topicRepository;

    public void initTopics() {
        if (topicRepository.count() > 0) {
            log.info("Topics already initialized");
            return;
        }

        log.info("Initializing topics...");
        List<Topic> topics = List.of(
                Topic.builder()
                        .code("TOPIC001")
                        .titleEn("Machine Learning Applications in Healthcare")
                        .description("Research and development of ML applications for healthcare diagnosis")
                        .status(TopicStatus.APPROVED)
                        .build(),
                Topic.builder()
                        .code("TOPIC002")
                        .titleEn("Blockchain-based Supply Chain Management")
                        .description("Development of a blockchain solution for supply chain tracking")
                        .status(TopicStatus.APPROVED)
                        .build(),
                Topic.builder()
                        .code("TOPIC003")
                        .titleEn("Quantum Computing Algorithms")
                        .description("Research on quantum algorithms for optimization problems")
                        .status(TopicStatus.APPROVED)
                        .build(),
                Topic.builder()
                        .code("TOPIC004")
                        .title("Software Architecture for Microservices")
                        .description("Design and implementation of microservices architecture patterns")
                        .status(TopicStatus.APPROVED)
                        .build(),
                Topic.builder()
                        .code("TOPIC004")
                        .studentId("2200900996")
                        .title("Tổng hợp nanocomposite Au/GO-PEG-OX-TSC ứng dụng làm chất ức chế ăn mòn kim loại")
                        .titleEn("Synthesis of Au/GO-PEG-OX-TSC nanocomposite for metal corrosion inhibition")
                        .status(TopicStatus.APPROVED)
                        .submittedAt(null)
                        .approvedAt(null)
                        .rejectionReason(null)
                        .build(),

                Topic.builder()
                        .code("TOPIC005")
                        .studentId("2200900997")
                        .title("Ảnh hưởng của một số thông số công nghệ đến tính chất của vecni Alkyd được tổng hợp từ dầu thực vật")
                        .titleEn("Effect of processing parameters on properties of alkyd varnish synthesized from vegetable oils")
                        .status(TopicStatus.APPROVED)
                        .submittedAt(null)
                        .approvedAt(null)
                        .rejectionReason(null)
                        .build(),

                Topic.builder()
                        .code("TOPIC006")
                        .studentId("2200900999")
                        .title("Tổng hợp vật liệu ZnO-TiO2 pha tạp Fe làm xúc tác quang hóa xử lý nước thải dệt nhuộm")
                        .titleEn("Synthesis of Fe-doped ZnO-TiO2 photocatalyst for textile wastewater treatment")
                        .status(TopicStatus.APPROVED)
                        .submittedAt(null)
                        .approvedAt(null)
                        .rejectionReason(null)
                        .build()


        );

        topicRepository.saveAll(topics);
        log.info("Initialized {} topics", topics.size());
    }
} 