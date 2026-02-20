package com.product.api.service.impl;

import com.product.api.dto.AuthDto;
import com.product.api.entity.AppUser;
import com.product.api.exception.ResourceNotFoundException;
import com.product.api.repository.AppUserRepository;
import com.product.api.security.JwtService;
import com.product.api.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

       
        String accessToken  = jwtService.generateAccessToken(buildUserDetails(user));
        String refreshToken = jwtService.generateRefreshToken();

      
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return buildResponse(accessToken, refreshToken);
    }

    @Override
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username '" + request.getUsername() + "' is already taken");
        }

        
        String role = (request.getRole() != null && request.getRole().startsWith("ROLE_"))
                ? request.getRole() : "ROLE_USER";

       
        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();
        userRepository.save(user);

        
        String accessToken  = jwtService.generateAccessToken(buildUserDetails(user));
        String refreshToken = jwtService.generateRefreshToken();

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return buildResponse(accessToken, refreshToken);
    }

    @Override
    public AuthDto.AuthResponse refreshToken(AuthDto.RefreshRequest request) {
       
        AppUser user = userRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired refresh token"));

     
        String newAccessToken  = jwtService.generateAccessToken(buildUserDetails(user));
        String newRefreshToken = jwtService.generateRefreshToken(); // old one is replaced

        
        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);

        return buildResponse(newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setRefreshToken(null); // invalidate refresh token
            userRepository.save(user);
        });
    }

    // ---- Helpers ----

    private UserDetails buildUserDetails(AppUser user) {
        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(user.getRole())))
                .build();
    }

    private AuthDto.AuthResponse buildResponse(String accessToken, String refreshToken) {
        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .build();
    }
}
