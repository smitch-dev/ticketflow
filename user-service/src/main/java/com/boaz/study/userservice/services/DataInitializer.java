package com.boaz.study.userservice.services;

import com.boaz.study.userservice.dtos.UserEvent;
import com.boaz.study.userservice.entities.AppPermission;
import com.boaz.study.userservice.entities.AppRole;
import com.boaz.study.userservice.repositories.AppPermissionRepository;
import com.boaz.study.userservice.repositories.AppRoleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppRoleRepository roleRepository;
    private final AppPermissionRepository permissionRepository;
    private final UserProducer userProducer;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Initialisation de TOUTES les Permissions (Scopes Keycloak)
        if (permissionRepository.count() == 0) {
            Arrays.asList(
                    "user:read", "user:create", "user:update", "user:delete", "user:manage-roles",
                    "ticket:read", "ticket:create", "ticket:update", "ticket:delete", "ticket:comment",
                    "document:upload", "document:read", "document:download",
                    "notification:read", "notification:send"
            ).forEach(p -> permissionRepository.save(AppPermission.builder().name(p).build()));
        }

        // 2. Initialisation des Rôles et liaisons avec les permissions
        if (roleRepository.count() == 0) {
            // Récupération des permissions pour les assignations
            AppPermission uRead = permissionRepository.findByName("user:read");
            AppPermission uCreate = permissionRepository.findByName("user:create");
            AppPermission uUpdate = permissionRepository.findByName("user:update");
            AppPermission uDelete = permissionRepository.findByName("user:delete");
            AppPermission uManage = permissionRepository.findByName("user:manage-roles");

            AppPermission tRead = permissionRepository.findByName("ticket:read");
            AppPermission tCreate = permissionRepository.findByName("ticket:create");
            AppPermission tUpdate = permissionRepository.findByName("ticket:update");
            AppPermission tDelete = permissionRepository.findByName("ticket:delete");
            AppPermission tComment = permissionRepository.findByName("ticket:comment");

            AppPermission dUpload = permissionRepository.findByName("document:upload");
            AppPermission dRead = permissionRepository.findByName("document:read");
            AppPermission dDownload = permissionRepository.findByName("document:download");

            AppPermission nRead = permissionRepository.findByName("notification:read");
            AppPermission nSend = permissionRepository.findByName("notification:send");

            // Rôle ADMIN : Accès total
            roleRepository.save(AppRole.builder()
                    .name("ADMIN")
                    .description("Administrateur complet")
                    .permissions(Arrays.asList(
                            uRead, uCreate, uUpdate, uDelete, uManage,
                            tRead, tCreate, tUpdate, tDelete, tComment,
                            dUpload, dRead, dDownload, nRead, nSend))
                    .build());

            // Rôle AGENT : Support technique et gestion opérationnelle
            roleRepository.save(AppRole.builder()
                    .name("AGENT")
                    .description("Agent de support technique")
                    .permissions(Arrays.asList(
                            uRead, tRead, tCreate, tUpdate, tComment,
                            dUpload, dRead, dDownload, nRead))
                    .build());

            // Rôle USER : Utilisateur standard (Consultation et création basique)
            roleRepository.save(AppRole.builder()
                    .name("USER")
                    .description("Utilisateur standard")
                    .permissions(Arrays.asList(
                            uRead, tRead, tCreate, tComment,
                            dUpload, dRead, dDownload))
                    .build());
        }

        // 3. Test de l'infrastructure Kafka (Heartbeat)
        UserEvent testEvent = UserEvent.builder()
                .eventType("SYSTEM_INIT")
                .username("system_admin")
                .email("admin@ticketflow.com")
                .message("Infrastructure de sécurité et RBAC mise à jour avec 15 permissions")
                .status("SUCCESS")
                .build();

        userProducer.sendUserEvent(testEvent);
    }
}