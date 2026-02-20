package com.product.api.service;

import com.product.api.dto.AuthDto;


public interface AuthService {


    AuthDto.AuthResponse login(AuthDto.LoginRequest request);

   
    AuthDto.AuthResponse register(AuthDto.RegisterRequest request);


    AuthDto.AuthResponse refreshToken(AuthDto.RefreshRequest request);


    void logout(String username);
}
