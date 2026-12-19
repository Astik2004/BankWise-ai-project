package com.bankwise.integration.controller;

import com.bankwise.controller.AdminRoleController;
import com.bankwise.dto.request.CreateRoleRequest;
import com.bankwise.dto.response.RoleResponse;
import com.bankwise.exception.DuplicateResourceException;
import com.bankwise.exception.GlobalExceptionHandler;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminRoleControllerIntegrationTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private AdminRoleController adminRoleController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminRoleController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createRoleReturns201() throws Exception {
        CreateRoleRequest req = new CreateRoleRequest("MANAGER", "Branch manager");
        RoleResponse res = new RoleResponse("r-1", "MANAGER", "Branch manager", Instant.now());
        when(userRoleService.createRole(any(CreateRoleRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/admin/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("MANAGER"));
    }

    @Test
    void createRoleBlankNameReturns422() throws Exception {
        CreateRoleRequest req = new CreateRoleRequest("  ", "Invalid");

        mockMvc.perform(post("/api/v1/admin/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void createDuplicateRoleReturns409() throws Exception {
        CreateRoleRequest req = new CreateRoleRequest("ADMIN", "Admin role");
        when(userRoleService.createRole(any(CreateRoleRequest.class)))
                .thenThrow(new DuplicateResourceException("Role already exists: ADMIN"));

        mockMvc.perform(post("/api/v1/admin/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Role already exists: ADMIN"));
    }

    @Test
    void listRolesReturns200() throws Exception {
        when(userRoleService.listRoles()).thenReturn(List.of(
                new RoleResponse("r-1", "USER", "Standard user", Instant.now()),
                new RoleResponse("r-2", "ADMIN", "Admin", Instant.now())
        ));

        mockMvc.perform(get("/api/v1/admin/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("USER"));
    }
}
