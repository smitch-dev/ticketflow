package com.boaz.study.userservice.services;

import com.boaz.study.userservice.entities.*;
import com.boaz.study.userservice.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {
    private final AppUserRepository userRepository;
    private final AppRoleRepository roleRepository;
    private final AppPermissionRepository permissionRepository;
    private final UserProducer userProducer;
    private final KeycloakService keycloakService; // Injection du service Keycloak réel

    @Override
    public AppUser addNewUser(AppUser appUser) {
        log.info("Début de la création de l'utilisateur : {}", appUser.getUsername());

        // 1. GESTION DES RÔLES (ID ou NOM)
        if (appUser.getRoles() == null || appUser.getRoles().isEmpty()) {
            log.warn("Aucun rôle spécifié pour {}", appUser.getUsername());
            appUser.setRoles(new ArrayList<>());
        } else {
            List<AppRole> attachedRoles = appUser.getRoles().stream()
                    .map(r -> {
                        if (r.getId() != null) {
                            AppRole roleById = roleRepository.findById(r.getId()).orElse(null);
                            if (roleById != null) return roleById;
                        }
                        if (r.getName() != null) {
                            AppRole roleByName = roleRepository.findByName(r.getName());
                            if (roleByName != null) return roleByName;
                        }
                        throw new RuntimeException("Rôle introuvable : " + (r.getId() != null ? r.getId() : r.getName()));
                    })
                    .collect(Collectors.toList());
            appUser.setRoles(attachedRoles);
        }

        // 2. SYNCHRONISATION KEYCLOAK RÉELLE (Fini la simulation !)
        try {
            String kId = keycloakService.createKeycloakUser(appUser);
            appUser.setKeycloakId(kId);
        } catch (Exception e) {
            log.error("KEYCLOAK KO, mais on continue pour la trace Zipkin : {}", e.getMessage());
            appUser.setKeycloakId("DUMMY_ID_" + System.currentTimeMillis());

        }

        // 3. STOCKAGE POSTGRESQL
        AppUser savedUser = userRepository.save(appUser);
        log.info("Utilisateur sauvegardé en DB avec ID: {}", savedUser.getId());

        // 4. PUBLICATION KAFKA
        try {
            userProducer.sendUserCreatedEvent(savedUser);
            log.info("Événement Kafka 'user.created' envoyé.");
        } catch (Exception e) {
            log.error("ÉCHEC Kafka pour {}: {}", savedUser.getUsername(), e.getMessage());
        }

        return savedUser;
    }

    @Override
    public List<AppUser> listUsers() {
        log.info("Récupération de la liste complète des utilisateurs");
        return userRepository.findAll();
    }

    @Override
    public AppRole addNewRole(AppRole appRole) {
        log.info("Ajout du rôle : {}", appRole.getName());
        return roleRepository.save(appRole);
    }

    @Override
    public void addRolesToUser(Long userId, List<String> roleNames) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<AppRole> roles = roleNames.stream()
                .map(name -> {
                    AppRole r = roleRepository.findByName(name);
                    if (r == null) throw new RuntimeException("Le rôle " + name + " n'existe pas");
                    return r;
                })
                .collect(Collectors.toList());

        user.getRoles().addAll(roles);
        userRepository.save(user);
    }

    @Override
    public void addPermissionsToRole(Long roleId, List<String> permissionNames) {
        AppRole role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé"));

        List<AppPermission> perms = permissionNames.stream()
                .map(name -> {
                    AppPermission p = permissionRepository.findByName(name);
                    if (p == null) throw new RuntimeException("Permission " + name + " inexistante");
                    return p;
                })
                .collect(Collectors.toList());

        role.getPermissions().addAll(perms);
        roleRepository.save(role);
    }

    @Override
    public AppUser loadUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public List<AppRole> listRoles() {
        return roleRepository.findAll();
    }

    @Override
    public List<AppPermission> listPermissions() {
        return permissionRepository.findAll();
    }
}