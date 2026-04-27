package com.boaz.study.userservice.services;

import com.boaz.study.userservice.entities.*;
import java.util.List;

public interface AccountService {
    List<AppUser> listUsers();
    AppUser addNewUser(AppUser appUser);
    AppRole addNewRole(AppRole appRole);
    void addRolesToUser(Long userId, List<String> roleNames);
    void addPermissionsToRole(Long roleId, List<String> permissionNames);
    AppUser loadUserById(Long id);
    List<AppRole> listRoles();
    List<AppPermission> listPermissions();
}