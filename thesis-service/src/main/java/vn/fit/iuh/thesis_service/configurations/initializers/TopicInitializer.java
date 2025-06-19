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
                        .title("Mô hình tính toán thông minh chẩn đoán tổn thương phổi")
                        .titleEn("Intelligent computational model for lung lesion diagnosis")
                        .description("Research and development of ML applications for healthcare diagnosis")
                        .status(TopicStatus.APPROVED)
                        .build(),

                Topic.builder()
                        .code("TOPIC002")
                        .title("Tối ưu hóa đầu tư trong danh mục cổ phiếu chia cổ tức")
                        .titleEn("Optimization of dividend‐yielding stock portfolios")
                        .description("Development of a blockchain solution for supply chain tracking")
                        .status(TopicStatus.APPROVED)
                        .build(),

                Topic.builder()
                        .code("TOPIC003")
                        .title("Hỗ trợ chẩn đoán bệnh qua ảnh tế bào máu sử dụng mô hình học sâu")
                        .titleEn("Assist disease diagnosis from blood cell images using deep‐learning models")
                        .description("Research on quantum algorithms for optimization problems")
                        .status(TopicStatus.APPROVED)
                        .build(),

                Topic.builder()
                        .code("TOPIC004")
                        .title("Tổng hợp nanocomposite Ag/UiO-66/Fe3O4 ứng dụng làm xúc tác chuyển hóa nitrophenol")
                        .titleEn("Synthesis of Ag/UiO-66/Fe3O4 nanocomposite catalyst for nitrophenol transformation")
                        .status(TopicStatus.APPROVED)
                        .build(),

                Topic.builder()
                        .code("TOPIC005")
                        .title("Tổng hợp vật liệu lai giữa nano bạc và nano oxit vỏ cối trên nền than hoạt tính ứng dụng xử lý chất hữu cơ")
                        .titleEn("Synthesis of core–shell silver–oxide hybrid supported on granular activated carbon for organic pollutant removal")
                        .status(TopicStatus.APPROVED)
                        .build(),

                Topic.builder()
                        .code("TOPIC006")
                        .title("Tổng hợp vật liệu ZIF-8 phát triển tại chỗ trên than hoạt tính, ứng dụng hấp phụ màu anion và mẫu phân tán")
                        .titleEn("In situ growth of ZIF-8 on activated carbon for anion dye adsorption and dispersive sampling")
                        .status(TopicStatus.APPROVED)
                        .build()
        );


        topicRepository.saveAll(topics);
        log.info("Initialized {} topics", topics.size());
    }
} 