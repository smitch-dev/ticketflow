package com.boaz.study.notificationservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recipient;   // Email ou ID de l'utilisateur
    private String message;     // Contenu de la notification
    private String type;        // USER_CREATED, TICKET_CREATED, STATUS_CHANGED, DOCUMENT_UPLOAD
    private LocalDateTime sentAt;
}