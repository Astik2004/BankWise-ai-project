package com.bankwise.service;

import com.bankwise.dto.response.AuthResponse;
import com.bankwise.dto.request.ChangePasswordRequest;
import com.bankwise.dto.request.LoginRequest;
import com.bankwise.dto.request.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse createAdmin(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    void logout(String authHeader);
}
