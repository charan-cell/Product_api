package com.product.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;


public class AuthDto {
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {

        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;
    }

    
    @Getter
    @Setter 
    @NoArgsConstructor 
    @AllArgsConstructor
    public static class RegisterRequest {

        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        
        private String role = "ROLE_USER";
    }

    
    @Getter
    @Setter
    @NoArgsConstructor 
    @AllArgsConstructor 
    @Builder
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;   
        private Long expiresIn;
    }

   
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshRequest {

        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }
}
