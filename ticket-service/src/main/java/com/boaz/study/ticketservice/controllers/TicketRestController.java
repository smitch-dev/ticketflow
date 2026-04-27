package com.boaz.study.ticketservice.controllers;

import com.boaz.study.ticketservice.dtos.TicketRequest;
import com.boaz.study.ticketservice.entities.Ticket;
import com.boaz.study.ticketservice.services.TicketServiceImpl;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Ticket Management", description = "Endpoints pour la gestion des tickets de support")
public class TicketRestController {

    private final TicketServiceImpl ticketService;

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ticket:create')")
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket createTicket(@RequestBody TicketRequest request, JwtAuthenticationToken token) {
        //extrait du sub (ID Keycloak) du token pour identifier le créateur
        String creatorId = token.getToken().getSubject();
        return ticketService.createTicket(request, creatorId);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ticket:read')")
    public Page<Ticket> getAllTickets(
            @Parameter(description = "Pagination (page, size, sort)") Pageable pageable) {
        return ticketService.getAllTickets(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ticket:read')")
    public Ticket getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_ticket:update')")
    public Ticket updateTicketStatus(
            @PathVariable Long id,
            @RequestParam String newStatus) {

        // Conversion de la String vers l'Enum TicketStatus
        com.boaz.study.ticketservice.entities.TicketStatus status =
                com.boaz.study.ticketservice.entities.TicketStatus.valueOf(newStatus.toUpperCase());

        return ticketService.updateStatus(id, status);
    }
}