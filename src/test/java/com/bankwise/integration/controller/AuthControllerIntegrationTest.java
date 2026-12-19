package com.bankwise.integration.controller;

import com.bankwise.controller.AuthController;
import com.bankwise.dto.request.LoginRequest;
import com.bankwise.dto.request.RegisterRequest;
import com.bankwise.dto.response.AuthResponse;
import com.bankwise.dto.response.UserResponse;
import com.bankwise.entity.AccountStatus;
import com.bankwise.exception.DuplicateResourceException;
import com.bankwise.exception.GlobalExceptionHandler;
import com.bankwise.service.AuthService;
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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerIntegrationTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerReturns201WithApiResponse() throws Exception {
        RegisterRequest req = new RegisterRequest("Astik", "Yadav", "astik@bankwise.com", "Pass@1234");
        UserResponse user = new UserResponse("u-1", "astik@bankwise.com", "Astik", "Yadav",
                Set.of("USER"), AccountStatus.ACTIVE, true, Instant.now());
        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new AuthResponse("jwt-token", "Bearer", user));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.data.user.roles[0]").value("USER"));
    }

    @Test
    void registerDuplicateEmailReturns409() throws Exception {
        RegisterRequest req = new RegisterRequest("Astik", "Yadav", "dup@bankwise.com", "Pass@1234");
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new DuplicateResourceException("Email already exists"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void registerInvalidPayloadReturns422() throws Exception {
        RegisterRequest bad = new RegisterRequest("", "", "not-an-email", "123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void loginReturns200WithToken() throws Exception {
        LoginRequest req = new LoginRequest("astik@bankwise.com", "Pass@1234");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new AuthResponse("login-jwt", "Bearer"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("login-jwt"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    @Test
    void logoutReturns200() throws Exception {
        doNothing().when(authService).logout("Bearer jwt-token");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
