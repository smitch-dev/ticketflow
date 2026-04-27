package com.boaz.study.notificationservice.consumers;

import com.boaz.study.notificationservice.dtos.TicketEvent;
import com.boaz.study.notificationservice.dtos.UserEvent;
import com.boaz.study.notificationservice.entities.Notification;
import com.boaz.study.notificationservice.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;

    // NOT-003 : Consommation de user.created - via mon DTO UserEvent
    @KafkaListener(
            topics = "user.created",
            groupId = "notif-group-user-final-v1",
            properties = {"spring.json.value.default.type=com.boaz.study.notificationservice.dtos.UserEvent"}
    )
    public void onUserCreated(UserEvent event) {
        log.info("Événement reçu : Création utilisateur {}", event.getUsername());
        saveNotification(event.getEmail(),
                "Bienvenue " + event.getFirstName() + " ! Votre compte a été créé.",
                "USER_CREATED");
    }

    // NOT-004 : Consommation de ticket.created - via mon DTO TicketEvent
    @KafkaListener(
            topics = "ticket.created",
            groupId = "notif-group-ticket-final-v1",
            properties = {"spring.json.value.default.type=com.boaz.study.notificationservice.dtos.TicketEvent"}
    )
    public void onTicketCreated(TicketEvent event) {
        log.info("Événement reçu : Nouveau ticket ID {}", event.getTicketId());
        saveNotification("support@entreprise.com",
                "Un nouveau ticket a été créé : " + (event.getTitle() != null ? event.getTitle() : "Sans titre"),
                "TICKET_CREATED");
    }

    // NOT-005 : Consommation de ticket.status.changed - via mon DTO TicketEvent
    @KafkaListener(
            topics = "ticket.status.changed",
            groupId = "notif-group-status-final-v1",
            properties = {"spring.json.value.default.type=com.boaz.study.notificationservice.dtos.TicketEvent"}
    )
    public void onStatusChanged(TicketEvent event) {
        log.info("Événement reçu : Changement de statut pour le ticket {}", event.getTicketId());

        String message = String.format("Le statut de votre ticket n°%d est passé à %s",
                event.getTicketId(), event.getStatus());

        saveNotification("client@test.com", message, "STATUS_CHANGED");
    }

    private void saveNotification(String recipient, String message, String type) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .message(message)
                .type(type)
                .sentAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
    }
}