package com.dillidera.identity.repository;

import com.dillidera.identity.entity.UserRole;
import com.dillidera.identity.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository
        extends JpaRepository<UserRole, UserRoleId> {
}
