package com.boaz.study.userservice.services;

import com.boaz.study.userservice.dtos.UserEvent;
import com.boaz.study.userservice.entities.AppUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Le topic configuré dans ton broker Kafka
    private static final String TOPIC = "user.created";

    /**
     * Utilisé par AccountServiceImpl pour envoyer l'utilisateur créé
     */
    public void sendUserCreatedEvent(AppUser user) {
        log.info("Envoi de l'événement de création pour l'utilisateur : {}", user.getUsername());
        try {
            this.kafkaTemplate.send(TOPIC, user);
            log.info("Message envoyé avec succès au topic {}", TOPIC);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi Kafka (AppUser) : {}", e.getMessage());
        }
    }

    /**
     * Utilisé par DataInitializer pour le test au démarrage (Heartbeat)
     */
    public void sendUserEvent(UserEvent event) {
        log.info("Envoi d'un événement système Kafka : {}", event.getEventType());
        try {
            this.kafkaTemplate.send(TOPIC, event);
            log.info("Événement système envoyé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi Kafka (UserEvent) : {}", e.getMessage());
        }
    }
}