package com.bankwise.service;

import com.bankwise.dto.request.CreateRoleRequest;
import com.bankwise.dto.response.RoleResponse;
import com.bankwise.dto.request.UpdateUserRolesRequest;
import com.bankwise.dto.response.UserResponse;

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
