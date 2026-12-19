package com.bankwise.modules.user.domain;

import com.bankwise.common.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "users")
public class User extends BaseEntity {

    @Indexed(unique = true)
    private String email;

    @ToString.Exclude
    private String passwordHash;
    private String firstName;
    private String lastName;
    @DocumentReference
    private Set<Role> roles = new HashSet<>();
    private AccountStatus accountStatus;
    private boolean emailVerified;
    private int failedLoginAttempts;
    private Instant lockedUntil;
    private Instant lastLoginAt;
    private Instant passwordChangedAt;
    private AuthProvider authProvider = AuthProvider.LOCAL;
    private String providerId;
    private String avatarUrl;
}
