package com.bankwise.modules.user.mapper;

import com.bankwise.modules.user.domain.Role;
import com.bankwise.modules.user.domain.User;
import com.bankwise.modules.user.dto.RoleResponse;
import com.bankwise.modules.user.dto.UserResponse;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Maps {@link User} and {@link Role} domain entities to API response DTOs.
 */
public final class UserMapper {

    private UserMapper() {
    }

    public static Set<String> extractRoleNames(User user) {
        if (user == null || user.getRoles() == null) {
            return Collections.emptySet();
        }
        return user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(Role::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId() != null ? user.getId().toString() : null,
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                extractRoleNames(user),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }

    public static RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(
                role.getId() != null ? role.getId().toString() : null,
                role.getName(),
                role.getDescription(),
                role.getCreatedAt()
        );
    }
}
