package com.boaz.study.notificationservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketEvent {
    private Long ticketId; //
    private String title;  //
    private String status; //
}