package com.bankwise.unit.mapper;

import com.bankwise.dto.response.RoleResponse;
import com.bankwise.dto.response.UserResponse;
import com.bankwise.entity.AccountStatus;
import com.bankwise.entity.Role;
import com.bankwise.entity.User;
import com.bankwise.mapper.UserMapper;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void testExtractRoleNamesHandlesNullAndFiltersNullEntries() {
        assertEquals(Set.of(), UserMapper.extractRoleNames(null));

        User user = new User();
        user.setRoles(null);
        assertEquals(Set.of(), UserMapper.extractRoleNames(user));

        Set<Role> roles = new HashSet<>();
        roles.add(new Role(Role.USER));
        roles.add(null);
        roles.add(new Role(null));
        user.setRoles(roles);

        assertEquals(Set.of("USER"), UserMapper.extractRoleNames(user));
    }

    @Test
    void testToUserResponseMapsAllFields() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        user.setEmail("a@bankwise.com");
        user.setFirstName("A");
        user.setLastName("B");
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setRoles(Set.of(new Role(Role.ADMIN), new Role(Role.USER)));

        UserResponse res = UserMapper.toUserResponse(user);

        assertEquals(id.toString(), res.id());
        assertEquals("a@bankwise.com", res.email());
        assertEquals("A", res.firstName());
        assertEquals("B", res.lastName());
        assertEquals(Set.of("ADMIN", "USER"), res.roles());
        assertEquals(AccountStatus.ACTIVE, res.status());
        assertTrue(res.emailVerified());
    }

    @Test
    void testToRoleResponseMapsAllFields() {
        UUID id = UUID.randomUUID();
        Role role = new Role("MANAGER", "Branch manager");
        role.setId(id);

        RoleResponse res = UserMapper.toRoleResponse(role);

        assertEquals(id.toString(), res.id());
        assertEquals("MANAGER", res.name());
        assertEquals("Branch manager", res.description());
    }
}
