package com.bankwise.unit.controller;

import com.bankwise.controller.AdminUserController;
import com.bankwise.dto.request.RegisterRequest;
import com.bankwise.dto.request.UpdateUserRolesRequest;
import com.bankwise.dto.response.ApiResponse;
import com.bankwise.dto.response.AuthResponse;
import com.bankwise.dto.response.UserResponse;
import com.bankwise.entity.AccountStatus;
import com.bankwise.service.AuthService;
import com.bankwise.service.UserRoleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private AdminUserController adminUserController;

    private UserResponse sampleUser(UUID userId, Set<String> roles) {
        return new UserResponse(userId.toString(), "u@bankwise.com", "A", "B", roles,
                AccountStatus.ACTIVE, true, Instant.now());
    }

    @Test
    void testCreateAdminReturnsCreated() {
        RegisterRequest request = new RegisterRequest("A", "B", "admin@bankwise.com", "Pass@1234");
        AuthResponse authResponse = new AuthResponse("jwt", "Bearer");
        when(authService.createAdmin(request)).thenReturn(authResponse);

        ResponseEntity<ApiResponse<AuthResponse>> response = adminUserController.createAdmin(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(authResponse, response.getBody().getData());
        verify(authService).createAdmin(request);
    }

    @Test
    void testListUsersAndGetUser() {
        UUID userId = UUID.randomUUID();
        UserResponse user = sampleUser(userId, Set.of("USER"));
        when(userRoleService.listUsers()).thenReturn(List.of(user));
        when(userRoleService.getUserById(userId)).thenReturn(user);

        assertEquals(1, adminUserController.listUsers().getBody().getData().size());
        assertEquals(user, adminUserController.getUser(userId).getBody().getData());
    }

    @Test
    void testUpdateAssignAndRemoveUserRoles() {
        UUID userId = UUID.randomUUID();
        UpdateUserRolesRequest request = new UpdateUserRolesRequest(Set.of("ADMIN", "USER"));
        UserResponse updated = sampleUser(userId, Set.of("ADMIN", "USER"));
        UserResponse reduced = sampleUser(userId, Set.of("USER"));

        when(userRoleService.updateUserRoles(userId, request)).thenReturn(updated);
        when(userRoleService.assignRoleToUser(userId, "ADMIN")).thenReturn(updated);
        when(userRoleService.removeRoleFromUser(userId, "ADMIN")).thenReturn(reduced);

        assertEquals(Set.of("ADMIN", "USER"), adminUserController.updateUserRoles(userId, request).getBody().getData().roles());
        assertEquals(Set.of("ADMIN", "USER"), adminUserController.assignRoleToUser(userId, "ADMIN").getBody().getData().roles());
        assertEquals(Set.of("USER"), adminUserController.removeRoleFromUser(userId, "ADMIN").getBody().getData().roles());
    }
}
