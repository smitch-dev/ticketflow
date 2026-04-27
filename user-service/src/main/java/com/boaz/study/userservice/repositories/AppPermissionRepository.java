package com.boaz.study.userservice.repositories;

import com.boaz.study.userservice.entities.AppPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppPermissionRepository extends JpaRepository<AppPermission, Long> {
    AppPermission findByName(String name);
}