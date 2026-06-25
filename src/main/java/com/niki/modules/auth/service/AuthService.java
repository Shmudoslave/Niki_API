package com.niki.modules.auth.service;

import com.niki.common.security.JwtService;
import com.niki.modules.auth.dto.request.LoginRequest;
import com.niki.modules.auth.dto.response.AuthResponse;
import com.niki.modules.auth.model.User;
import com.niki.modules.auth.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String token = jwtService.generateToken(user);

        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getAvatar(),
                user.getBio(),
                user.getCity(),
                true
        );

        return new AuthResponse(token, 30L * 24 * 60 * 60, userInfo);
    }
}