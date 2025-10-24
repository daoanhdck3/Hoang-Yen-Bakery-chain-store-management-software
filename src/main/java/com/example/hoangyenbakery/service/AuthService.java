package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.LoginRequest;
import com.example.hoangyenbakery.entity.dto.request.RegisterRequest;
import com.example.hoangyenbakery.entity.dto.response.AuthResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    ServiceResult<AuthResponse> login(LoginRequest request, HttpServletResponse response);
    void register(RegisterRequest request);
    String refreshToken(HttpServletRequest request);
    void createNewAcc(CreateNewAccDTO createNewAccDTO);
}
