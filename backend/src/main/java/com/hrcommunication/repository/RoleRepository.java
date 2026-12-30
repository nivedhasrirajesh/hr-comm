package com.hrcommunication.repository;

import com.hrcommunication.entity.Role;
import com.hrcommunication.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
