package com.boaz.study.ticketservice.dtos;

import lombok.Data;

@Data
public class TicketRequest {
    private String title;
    private String description;
    private String priority;
    private String assigneeId; //  (TKT-006)
}