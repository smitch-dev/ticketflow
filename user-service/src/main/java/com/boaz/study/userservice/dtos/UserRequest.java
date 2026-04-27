package com.boaz.study.userservice.dtos; // Vérifie bien le package

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String password;
}