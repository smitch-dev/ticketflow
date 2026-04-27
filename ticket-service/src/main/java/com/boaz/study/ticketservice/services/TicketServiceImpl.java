package com.boaz.study.ticketservice.services;


import com.boaz.study.ticketservice.clients.UserClient;
import com.boaz.study.ticketservice.dtos.TicketRequest;
import com.boaz.study.ticketservice.dtos.UserDTO;
import com.boaz.study.ticketservice.entities.Ticket;
import com.boaz.study.ticketservice.entities.TicketStatus;
import com.boaz.study.ticketservice.producers.TicketEventProducer;
import com.boaz.study.ticketservice.repositories.TicketRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class TicketServiceImpl {
    private final TicketRepository ticketRepository;
    private final UserClient userClient;
    private final TicketEventProducer eventProducer;

    public Ticket createTicket(TicketRequest request, String creatorId) {
        // TKT-006 : Appel Feign
        UserDTO assignee = userClient.getUserById(request.getAssigneeId());

        // On s'assure de manipuler des Strings pour le builder de l'entité Ticket
        String finalAssigneeId = (assignee != null && assignee.getId() != null)
                ? String.valueOf(assignee.getId())
                : String.valueOf(request.getAssigneeId());

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(TicketStatus.OPEN)
                .creatorId(creatorId)
                .assigneeId(finalAssigneeId) // Maintenant compatible avec ton entité Ticket
                .createdAt(LocalDateTime.now())
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);
        eventProducer.emitTicketCreated(savedTicket);

        return savedTicket;
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket introuvable"));
    }

    public Ticket updateStatus(Long id, TicketStatus newStatus) {
        // 1. je récupère le ticket
        Ticket ticket = getTicketById(id);

        // 2. je met à jour l'entité
        ticket.setStatus(newStatus);
        ticket.setUpdatedAt(LocalDateTime.now());

        // 3. je sauvegarde
        Ticket updated = ticketRepository.save(ticket);

        // 4. je prépare l'événement Kafka
        com.boaz.study.ticketservice.dtos.TicketEvent event =
                com.boaz.study.ticketservice.dtos.TicketEvent.builder()
                        .ticketId(updated.getId())
                        .status(updated.getStatus().name())
                        .title(updated.getTitle()) // On ajoute le titre au passage
                        .build();
        // 5. enfin j'envoie l'objet au producer
        eventProducer.emitStatusChanged(event);

        return updated;
    }

    public Page<Ticket> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }
}