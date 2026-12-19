package com.bankwise.modules.user.service;

import com.bankwise.modules.user.dto.CreateRoleRequest;
import com.bankwise.modules.user.dto.RoleResponse;
import com.bankwise.modules.user.dto.UpdateUserRolesRequest;
import com.bankwise.modules.user.dto.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserRoleService {

    RoleResponse createRole(CreateRoleRequest request);

    List<RoleResponse> listRoles();

    List<UserResponse> listUsers();

    UserResponse getUserById(UUID userId);

    UserResponse updateUserRoles(UUID userId, UpdateUserRolesRequest request);

    UserResponse assignRoleToUser(UUID userId, String roleName);

    UserResponse removeRoleFromUser(UUID userId, String roleName);
}
