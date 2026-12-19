package com.bankwise.unit.security;

import com.bankwise.entity.AccountStatus;
import com.bankwise.entity.Role;
import com.bankwise.entity.User;
import com.bankwise.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CustomUserDetailsTest {

    @Test
    void testDelegatesDirectlyToWrappedUser() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        user.setEmail("dev@bankwise.com");
        user.setPasswordHash("hashed");
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setRoles(Set.of(new Role(Role.ADMIN), new Role(Role.USER)));

        CustomUserDetails details = CustomUserDetails.fromUser(user);

        assertSame(user, details.getUser());
        assertEquals(id, details.getUserId());
        assertEquals("dev@bankwise.com", details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isCredentialsNonExpired());
        assertEquals(
                Set.of("ROLE_ADMIN", "ROLE_USER"),
                details.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet())
        );
    }

    @Test
    void testLockedOrUnverifiedUserFlags() {
        User user = new User();
        user.setAccountStatus(AccountStatus.LOCKED);
        user.setEmailVerified(false);

        CustomUserDetails details = new CustomUserDetails(user);

        assertFalse(details.isAccountNonLocked());
        assertFalse(details.isEnabled());
    }

    @Test
    void testNullUserThrows() {
        assertThrows(NullPointerException.class, () -> CustomUserDetails.fromUser(null));
    }
}
