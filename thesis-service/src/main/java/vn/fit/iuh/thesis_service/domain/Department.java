package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Department.java
 * @date 6/8/2025 4:18 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("departments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Department extends Auditable{
    @Id
    private String departmentId;

    private String name;

    private List<String> topicIds;
    private List<String> studentIds;
    private List<String> committeeIds;
    private List<String> programIds;

}
