package com.boaz.study.ticketservice.consumers;

import com.boaz.study.ticketservice.repositories.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentConsumer {

    private final TicketRepository ticketRepository;

    @KafkaListener(topics = "document.uploaded", groupId = "ticket-group")
    public void onDocumentUploaded(Long documentId) {
        log.info(">>>> [KAFKA RECEIVE] Liaison du document ID: {}", documentId);

        // Logique de liaison automatique :
        // On récupère le dernier ticket sans document pour le test
        ticketRepository.findAll().stream()
                .filter(t -> t.getDocumentId() == null)
                .findFirst()
                .ifPresent(ticket -> {
                    ticket.setDocumentId(documentId);
                    ticketRepository.save(ticket);
                    log.info(">>>> [SUCCESS] Ticket ID {} lié au document ID {}", ticket.getId(), documentId);
                });
    }
}