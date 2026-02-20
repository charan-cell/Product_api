package com.product.api.controller;

import com.product.api.dto.ApiResponse;
import com.product.api.dto.AuthDto;
import com.product.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, Login, Refresh Token, Logout")
public class AuthController {

    private final AuthService authService;

  
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates account and returns JWT tokens")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> register(
            @Valid @RequestBody AuthDto.RegisterRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(authService.register(request), "Registration successful")
        );
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate and receive JWT access + refresh tokens")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> login(
            @Valid @RequestBody AuthDto.LoginRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(authService.login(request), "Login successful")
        );
    }

   
    @PostMapping("/refresh")
    @Operation(summary = "Refresh Token", description = "Get a new access token using your refresh token")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> refresh(
            @Valid @RequestBody AuthDto.RefreshRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(authService.refreshToken(request), "Token refreshed successfully")
        );
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Invalidates the refresh token for the current user")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        authService.logout(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }
}
