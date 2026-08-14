package com.medislot.service;

import com.medislot.dto.request.LoginRequest;
import com.medislot.dto.request.RegisterRequest;
import com.medislot.dto.response.AuthResponse;
import com.medislot.dto.response.UserResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getCurrentUser(String userId);
}
