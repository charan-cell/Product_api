package com.product.api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "app_user",
    indexes = {
        @Index(name = "idx_user_username",      columnList = "username"),
        @Index(name = "idx_user_refresh_token", columnList = "refresh_token")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String username;

    @Column(nullable = false)
    private String password; // BCrypt hashed

    @Column(nullable = false, length = 50)
    private String role;

    @Column(name = "refresh_token", length = 512)
    private String refreshToken;
}
