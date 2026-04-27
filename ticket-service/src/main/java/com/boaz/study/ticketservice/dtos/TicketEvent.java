package com.boaz.study.ticketservice.dtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketEvent {
    private Long ticketId;
    private String title;
    private String status;
}