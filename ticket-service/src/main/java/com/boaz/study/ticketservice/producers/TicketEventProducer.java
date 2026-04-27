package com.boaz.study.ticketservice.producers;

import com.boaz.study.ticketservice.dtos.TicketEvent;
import com.boaz.study.ticketservice.entities.Ticket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void emitTicketCreated(Ticket ticket) {
        log.info("Envoi événement Kafka pour la création du ticket : {}", ticket.getId());

        // On transforme l'entité en DTO juste avant l'envoi
        TicketEvent event = new TicketEvent();
        event.setTicketId(ticket.getId());
        event.setTitle(ticket.getTitle());
        event.setStatus("OPEN"); // Ou ticket.getStatus().name()

        // C'est cet objet DTO qu'on envoie, pas l'entité @Entity
        kafkaTemplate.send("ticket.created", event);
    }

    // Dans TicketEventProducer.java
    public void emitStatusChanged(com.boaz.study.ticketservice.dtos.TicketEvent event) {
        // Spring Kafka va automatiquement transformer l'objet en JSON
        kafkaTemplate.send("ticket.status.changed", event);
    }
}