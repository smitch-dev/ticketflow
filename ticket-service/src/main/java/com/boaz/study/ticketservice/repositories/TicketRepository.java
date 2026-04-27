package com.boaz.study.ticketservice.repositories;

import com.boaz.study.ticketservice.entities.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // gestion de la pagination via  l'argument Pageable
}