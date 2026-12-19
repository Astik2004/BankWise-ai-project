package com.bankwise.integration.controller;

import com.bankwise.controller.AdminUserController;
import com.bankwise.dto.request.UpdateUserRolesRequest;
import com.bankwise.dto.response.UserResponse;
import com.bankwise.entity.AccountStatus;
import com.bankwise.exception.BusinessException;
import com.bankwise.exception.GlobalExceptionHandler;
import com.bankwise.exception.ResourceNotFoundException;
import com.bankwise.service.AuthService;
import com.bankwise.service.UserRoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerIntegrationTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthService authService;

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private AdminUserController adminUserController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminUserController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private UserResponse userDto(UUID id, Set<String> roles) {
        return new UserResponse(id.toString(), "u@bankwise.com", "A", "B", roles,
                AccountStatus.ACTIVE, true, Instant.now());
    }

    @Test
    void listUsersReturns200() throws Exception {
        UUID id = UUID.randomUUID();
        when(userRoleService.listUsers()).thenReturn(List.of(userDto(id, Set.of("USER"))));

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(id.toString()));
    }

    @Test
    void getMissingUserReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(userRoleService.getUserById(id))
                .thenThrow(new ResourceNotFoundException("User not found with id: " + id));

        mockMvc.perform(get("/api/v1/admin/users/{userId}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUserRolesReturns200() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateUserRolesRequest req = new UpdateUserRolesRequest(Set.of("ADMIN", "USER"));
        when(userRoleService.updateUserRoles(eq(id), any(UpdateUserRolesRequest.class)))
                .thenReturn(userDto(id, Set.of("ADMIN", "USER")));

        mockMvc.perform(put("/api/v1/admin/users/{userId}/roles", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.roles.length()").value(2));
    }

    @Test
    void updateUserRolesWithEmptySetReturns422() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateUserRolesRequest bad = new UpdateUserRolesRequest(Set.of());

        mockMvc.perform(put("/api/v1/admin/users/{userId}/roles", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void assignAndRemoveRoleEndpoints() throws Exception {
        UUID id = UUID.randomUUID();
        when(userRoleService.assignRoleToUser(id, "ADMIN")).thenReturn(userDto(id, Set.of("USER", "ADMIN")));
        when(userRoleService.removeRoleFromUser(id, "ADMIN"))
                .thenThrow(new BusinessException("User must have at least one role"));

        mockMvc.perform(post("/api/v1/admin/users/{userId}/roles/{roleName}", id, "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles.length()").value(2));

        mockMvc.perform(delete("/api/v1/admin/users/{userId}/roles/{roleName}", id, "ADMIN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User must have at least one role"));
    }
}
