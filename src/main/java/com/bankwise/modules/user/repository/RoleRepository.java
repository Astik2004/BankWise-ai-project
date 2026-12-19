package com.bankwise.modules.user.repository;

import com.bankwise.modules.user.domain.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends MongoRepository<Role, UUID> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);
}
