package com.bankwise.unit.security;

import com.bankwise.entity.User;
import com.bankwise.repository.UserRepository;
import com.bankwise.security.CustomUserDetails;
import com.bankwise.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void testLoadUserByUsernameNormalizesEmailAndReturnsCustomUserDetails() {
        User user = new User();
        user.setEmail("admin@bankwise.com");
        when(userRepository.findByEmail("admin@bankwise.com")).thenReturn(Optional.of(user));

        UserDetails result = userDetailsService.loadUserByUsername("  ADMIN@BankWise.COM ");

        assertInstanceOf(CustomUserDetails.class, result);
        assertSame(user, ((CustomUserDetails) result).getUser());
    }

    @Test
    void testLoadUserByUsernameBlankOrMissingThrows() {
        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("   "));

        when(userRepository.findByEmail("missing@bankwise.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@bankwise.com"));
    }
}
