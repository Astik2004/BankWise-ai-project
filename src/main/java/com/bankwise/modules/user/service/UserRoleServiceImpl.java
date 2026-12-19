package com.bankwise.modules.user.service;

import com.bankwise.common.exception.BusinessException;
import com.bankwise.common.exception.DuplicateResourceException;
import com.bankwise.common.exception.ResourceNotFoundException;
import com.bankwise.modules.user.domain.Role;
import com.bankwise.modules.user.domain.User;
import com.bankwise.modules.user.dto.CreateRoleRequest;
import com.bankwise.modules.user.dto.RoleResponse;
import com.bankwise.modules.user.dto.UpdateUserRolesRequest;
import com.bankwise.modules.user.dto.UserResponse;
import com.bankwise.modules.user.mapper.UserMapper;
import com.bankwise.modules.user.repository.RoleRepository;
import com.bankwise.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public RoleResponse createRole(CreateRoleRequest request) {
        String roleName = normalizeRoleName(request.name());
        if (roleRepository.existsByName(roleName)) {
            throw new DuplicateResourceException("Role already exists: " + roleName);
        }

        String description = StringUtils.hasText(request.description())
                ? request.description().trim()
                : null;
        Role saved = roleRepository.save(new Role(roleName, description));
        log.info("Created new role: name={}", saved.getName());
        return UserMapper.toRoleResponse(saved);
    }

    @Override
    public List<RoleResponse> listRoles() {
        return roleRepository.findAll().stream()
                .map(UserMapper::toRoleResponse)
                .toList();
    }

    @Override
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toUserResponse)
                .toList();
    }

    @Override
    public UserResponse getUserById(UUID userId) {
        return UserMapper.toUserResponse(findUser(userId));
    }

    @Override
    public UserResponse updateUserRoles(UUID userId, UpdateUserRolesRequest request) {
        if (request == null || request.roles() == null || request.roles().isEmpty()) {
            throw new BusinessException("At least one role is required");
        }

        User user = findUser(userId);
        Set<Role> resolvedRoles = request.roles().stream()
                .map(this::normalizeRoleName)
                .map(this::findRole)
                .collect(Collectors.toCollection(HashSet::new));

        user.setRoles(resolvedRoles);
        User saved = userRepository.save(user);
        log.info("Updated roles for userId={} to {}", saved.getId(), UserMapper.extractRoleNames(saved));
        return UserMapper.toUserResponse(saved);
    }

    @Override
    public UserResponse assignRoleToUser(UUID userId, String roleName) {
        User user = findUser(userId);
        Role role = findRole(normalizeRoleName(roleName));

        Set<Role> updatedRoles = user.getRoles() != null
                ? new HashSet<>(user.getRoles())
                : new HashSet<>();
        updatedRoles.add(role);

        user.setRoles(updatedRoles);
        User saved = userRepository.save(user);
        log.info("Assigned role={} to userId={}", role.getName(), saved.getId());
        return UserMapper.toUserResponse(saved);
    }

    @Override
    public UserResponse removeRoleFromUser(UUID userId, String roleName) {
        User user = findUser(userId);
        Role role = findRole(normalizeRoleName(roleName));

        Set<Role> currentRoles = user.getRoles() != null
                ? new HashSet<>(user.getRoles())
                : new HashSet<>();

        if (!currentRoles.remove(role)) {
            throw new BusinessException("User does not have role: " + role.getName());
        }
        if (currentRoles.isEmpty()) {
            throw new BusinessException("User must have at least one role");
        }

        user.setRoles(currentRoles);
        User saved = userRepository.save(user);
        log.info("Removed role={} from userId={}", role.getName(), saved.getId());
        return UserMapper.toUserResponse(saved);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private Role findRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
    }

    private String normalizeRoleName(String rawRoleName) {
        if (!StringUtils.hasText(rawRoleName)) {
            throw new BusinessException("Role name cannot be blank");
        }
        String normalized = rawRoleName.trim().toUpperCase(Locale.ROOT);
        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring("ROLE_".length());
        }
        if (!StringUtils.hasText(normalized)) {
            throw new BusinessException("Role name cannot be blank");
        }
        return normalized;
    }
}
