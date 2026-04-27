package com.boaz.study.userservice.controllers;

import com.boaz.study.userservice.dtos.UserRequest;
import com.boaz.study.userservice.entities.*;
import com.boaz.study.userservice.services.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserRestController {

    private final AccountService accountService;

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('SCOPE_user:create')")
    public ResponseEntity<AppUser> createUser(@RequestBody UserRequest request) {
        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .password(request.getPassword())
                .build();
        return ResponseEntity.status(201).body(accountService.addNewUser(user));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('SCOPE_user:read')")
    public List<AppUser> getAllUsers() {
        return accountService.listUsers();
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAuthority('SCOPE_user:read')")
    public AppUser getUser(@PathVariable Long id) {
        return accountService.loadUserById(id);
    }

    @PutMapping("/users/{id}/roles")
    @PreAuthorize("hasAuthority('SCOPE_user:manage-roles')")
    public void assignRoles(@PathVariable Long id, @RequestBody List<String> roles) {
        accountService.addRolesToUser(id, roles);
    }

    @PostMapping("/roles")
    @PreAuthorize("hasAuthority('SCOPE_user:manage-roles')")
    public AppRole createRole(@RequestBody AppRole role) {
        return accountService.addNewRole(role);
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('SCOPE_user:read')")
    public List<AppRole> getAllRoles() {
        return accountService.listRoles();
    }

    @PutMapping("/roles/{id}/permissions")
    @PreAuthorize("hasAuthority('SCOPE_user:manage-roles')")
    public void assignPermissions(@PathVariable Long id, @RequestBody List<String> perms) {
        accountService.addPermissionsToRole(id, perms);
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('SCOPE_user:read')")
    public List<AppPermission> getAllPermissions() {
        return accountService.listPermissions();
    }
}