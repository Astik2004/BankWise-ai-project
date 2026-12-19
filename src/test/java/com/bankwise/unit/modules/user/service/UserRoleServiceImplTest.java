package com.bankwise.unit.modules.user.service;

import com.bankwise.common.exception.BusinessException;
import com.bankwise.common.exception.DuplicateResourceException;
import com.bankwise.common.exception.ResourceNotFoundException;
import com.bankwise.modules.user.domain.AccountStatus;
import com.bankwise.modules.user.domain.Role;
import com.bankwise.modules.user.domain.User;
import com.bankwise.modules.user.dto.CreateRoleRequest;
import com.bankwise.modules.user.dto.RoleResponse;
import com.bankwise.modules.user.dto.UpdateUserRolesRequest;
import com.bankwise.modules.user.dto.UserResponse;
import com.bankwise.modules.user.repository.RoleRepository;
import com.bankwise.modules.user.repository.UserRepository;
import com.bankwise.modules.user.service.UserRoleServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserRoleServiceImpl userRoleService;

    @Test
    void testCreateRoleSuccess() {
        CreateRoleRequest request = new CreateRoleRequest("role_manager", "Branch manager");
        when(roleRepository.existsByName("MANAGER")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));

        RoleResponse response = userRoleService.createRole(request);

        assertEquals("MANAGER", response.name());
        assertEquals("Branch manager", response.description());
    }

    @Test
    void testCreateDuplicateRoleThrows() {
        when(roleRepository.existsByName("ADMIN")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userRoleService.createRole(new CreateRoleRequest("admin", "Admin")));
    }

    @Test
    void testUpdateUserRolesSuccess() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("user@bankwise.com");
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setRoles(Set.of(new Role(Role.USER)));

        Role adminRole = new Role(Role.ADMIN);
        Role userRole = new Role(Role.USER);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userRoleService.updateUserRoles(
                userId, new UpdateUserRolesRequest(Set.of("ADMIN", "USER")));

        assertEquals(Set.of("ADMIN", "USER"), response.roles());
    }

    @Test
    void testAssignRoleToUserSuccess() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("user@bankwise.com");
        user.setRoles(Set.of(new Role(Role.USER)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(new Role(Role.ADMIN)));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userRoleService.assignRoleToUser(userId, "admin");

        assertEquals(Set.of("USER", "ADMIN"), response.roles());
    }

    @Test
    void testRemoveLastRoleThrows() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setRoles(Set.of(new Role(Role.USER)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(new Role(Role.USER)));

        assertThrows(BusinessException.class,
                () -> userRoleService.removeRoleFromUser(userId, "USER"));
    }

    @Test
    void testUpdateRolesMissingUserThrows() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userRoleService.updateUserRoles(userId, new UpdateUserRolesRequest(Set.of("USER"))));
    }
}
