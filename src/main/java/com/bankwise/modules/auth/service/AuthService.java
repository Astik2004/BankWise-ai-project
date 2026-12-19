package com.bankwise.modules.auth.service;

import com.bankwise.modules.auth.dto.AuthResponse;
import com.bankwise.modules.auth.dto.ChangePasswordRequest;
import com.bankwise.modules.auth.dto.LoginRequest;
import com.bankwise.modules.auth.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse createAdmin(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    void logout(String authHeader);
}
