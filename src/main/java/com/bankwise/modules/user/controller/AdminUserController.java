package com.bankwise.modules.user.controller;

import com.bankwise.common.response.ApiResponse;
import com.bankwise.modules.auth.dto.AuthResponse;
import com.bankwise.modules.auth.dto.RegisterRequest;
import com.bankwise.modules.auth.service.AuthService;
import com.bankwise.modules.user.dto.UpdateUserRolesRequest;
import com.bankwise.modules.user.dto.UserResponse;
import com.bankwise.modules.user.service.UserRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminUserController {

    private final AuthService authService;
    private final UserRoleService userRoleService;

    @PostMapping("/create-admin")
    public ResponseEntity<ApiResponse<AuthResponse>> createAdmin(@Valid @RequestBody RegisterRequest request) {
        log.info("Administrator initiated admin creation for email: {}", request.email());

        AuthResponse response = authService.createAdmin(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin user created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> listUsers() {
        List<UserResponse> users = userRoleService.listUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable UUID userId) {
        UserResponse user = userRoleService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    @PutMapping("/{userId}/roles")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRoles(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRolesRequest request) {
        log.info("Administrator updating roles for userId={}", userId);
        UserResponse response = userRoleService.updateUserRoles(userId, request);
        return ResponseEntity.ok(ApiResponse.success("User roles updated successfully", response));
    }

    @PostMapping("/{userId}/roles/{roleName}")
    public ResponseEntity<ApiResponse<UserResponse>> assignRoleToUser(
            @PathVariable UUID userId,
            @PathVariable String roleName) {
        log.info("Administrator assigning role={} to userId={}", roleName, userId);
        UserResponse response = userRoleService.assignRoleToUser(userId, roleName);
        return ResponseEntity.ok(ApiResponse.success("Role assigned to user successfully", response));
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    public ResponseEntity<ApiResponse<UserResponse>> removeRoleFromUser(
            @PathVariable UUID userId,
            @PathVariable String roleName) {
        log.info("Administrator removing role={} from userId={}", roleName, userId);
        UserResponse response = userRoleService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(ApiResponse.success("Role removed from user successfully", response));
    }
}

