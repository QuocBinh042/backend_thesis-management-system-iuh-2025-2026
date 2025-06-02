package vn.iuh.fit.identity.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file User.java
 * @date 5/7/2025 3:45 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User  {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String username;
    private String password;
}
