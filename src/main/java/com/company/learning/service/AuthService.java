package com.company.learning.service;

import com.company.learning.dto.request.LoginRequest;
import com.company.learning.dto.request.RegisterRequest;
import com.company.learning.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
