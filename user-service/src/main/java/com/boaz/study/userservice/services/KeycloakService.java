package com.boaz.study.userservice.services;

import com.boaz.study.userservice.entities.AppUser;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class KeycloakService {
    private final Keycloak keycloak;
    @Value("${keycloak.realm}") private String realm;

    public String createKeycloakUser(AppUser appUser) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(appUser.getUsername());
        user.setEmail(appUser.getEmail());
        user.setEnabled(true);

        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(appUser.getPassword());
        cred.setTemporary(false);
        user.setCredentials(Collections.singletonList(cred));

        var response = keycloak.realm(realm).users().create(user);
        if (response.getStatus() != 201) throw new RuntimeException("Keycloak Error");

        String path = response.getLocation().getPath();
        return path.substring(path.lastIndexOf("/") + 1);
    }
}