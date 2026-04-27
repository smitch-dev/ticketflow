package com.boaz.study.userservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_permissions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AppPermission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;
}