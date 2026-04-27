package com.boaz.study.notificationservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
}