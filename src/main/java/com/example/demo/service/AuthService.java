package com.example.demo.service;

import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.User;
import com.example.demo.dto.JwtRes;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.TokenRefreshResponse;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public JwtRes login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            User user = userService.findByUsername(loginRequest.getUsername());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            return JwtRes.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .fullName(user.getFullName())
                    .role(user.getRole())
                    .type("Bearer")
                    .build();
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    public TokenRefreshResponse refreshAccessToken(String refreshTokenString) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenString);
        refreshTokenService.verifyExpiration(refreshToken);

        String newAccessToken = jwtTokenProvider.generateAccessTokenFromUsername(
                refreshToken.getUser().getUsername()
        );

        return TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenString)  // Keep the same refresh token
                .type("Bearer")
                .build();
    }

    public void logout(String username) {
        User user = userService.findByUsername(username);
        refreshTokenService.revokeAllUserTokens(user.getId());
    }
}

