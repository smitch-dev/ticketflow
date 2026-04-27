package com.boaz.study.ticketservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    private String priority; // LOW, MEDIUM, HIGH

    private String creatorId; // ID Keycloak (récupéré du JWT)
    private String assigneeId; // ID Keycloak (validé via Feign)
    private Long documentId;

    @ElementCollection
    private List<String> attachmentIds; // Références vers document-service

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}