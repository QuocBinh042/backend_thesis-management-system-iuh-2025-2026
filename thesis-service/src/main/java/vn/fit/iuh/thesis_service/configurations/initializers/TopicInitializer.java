package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;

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
                        .title("Ảnh hưởng của môi trường và cá nhân đến ý định mua sắm trực tuyến của người tiêu dùng đối với thương hiệu thời trang nội địa trên mạng xã hội")
                        .titleEn("The influence of environmental and personal factors on consumer purchase intention for local fashion brands on social media platforms")
                        .build(),

                Topic.builder()
                        .title("Những yếu tố tác động đến nhận thức tính hữu ích và ý định áp dụng trí tuệ nhân tạo trong các doanh nghiệp sản xuất ở khu vực Đông Nam bộ")
                        .titleEn("Factors affecting the perceived usefulness and intention to adopt artificial intelligence in manufacturing enterprises in the Southeast region")
                        .build(),

                Topic.builder()
                        .title("Các yếu tố ảnh hưởng đến ý định và hành vi sử dụng blockchain tại Thành phố Hồ Chí Minh")
                        .titleEn("Factors affecting the intention and behavior to adopt blockchain technology in Ho Chi Minh City")
                        .build(),

                Topic.builder()
                        .title("Ảnh hưởng của việc sử dụng công nghệ thông tin và truyền thông ngoài giờ làm việc cho mục đích công việc đến xung đột công việc - gia đình và sự gắn kết của nhân viên")
                        .titleEn("The impact of using information and communication technologies outside of work hours on work-family conflict and employee engagement")
                        .build(),

                Topic.builder()
                        .title("Tổng hợp vật liệu lai giữa nano bạc và nano oxit vỏ cối trên nền than hoạt tính ứng dụng xử lý chất hữu cơ")
                        .build(),

                Topic.builder()
                        .title("Tổng hợp vật liệu ZIF-8 phát triển tại chỗ trên than hoạt tính, ứng dụng hấp phụ màu anion và mẫu phân tán")
                        .build()
        );


        topicRepository.saveAll(topics);
        log.info("Initialized {} topics", topics.size());
    }
} 