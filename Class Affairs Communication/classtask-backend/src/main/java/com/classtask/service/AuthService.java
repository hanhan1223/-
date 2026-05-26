package com.classtask.service;

import com.classtask.model.dto.request.ChangePasswordRequest;
import com.classtask.model.dto.request.LoginRequest;
import com.classtask.model.dto.request.RegisterRequest;
import com.classtask.model.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void logout();

    LoginResponse refreshToken(String refreshToken);

    void changePassword(ChangePasswordRequest request);
}
