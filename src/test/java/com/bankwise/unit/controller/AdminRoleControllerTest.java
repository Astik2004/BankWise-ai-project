package com.bankwise.unit.controller;

import com.bankwise.controller.AdminRoleController;
import com.bankwise.dto.request.CreateRoleRequest;
import com.bankwise.dto.response.ApiResponse;
import com.bankwise.dto.response.RoleResponse;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminRoleControllerTest {

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private AdminRoleController adminRoleController;

    @Test
    void testCreateRoleReturnsCreated() {
        CreateRoleRequest request = new CreateRoleRequest("MANAGER", "Branch manager");
        RoleResponse roleResponse = new RoleResponse("id-1", "MANAGER", "Branch manager", Instant.now());
        when(userRoleService.createRole(request)).thenReturn(roleResponse);

        ResponseEntity<ApiResponse<RoleResponse>> response = adminRoleController.createRole(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Role created successfully", response.getBody().getMessage());
        assertEquals(roleResponse, response.getBody().getData());
        verify(userRoleService).createRole(request);
    }

    @Test
    void testListRolesReturnsOk() {
        List<RoleResponse> roles = List.of(
                new RoleResponse("id-1", "USER", "Standard user", Instant.now()),
                new RoleResponse("id-2", "ADMIN", "Admin", Instant.now())
        );
        when(userRoleService.listRoles()).thenReturn(roles);

        ResponseEntity<ApiResponse<List<RoleResponse>>> response = adminRoleController.listRoles();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(userRoleService).listRoles();
    }
}
