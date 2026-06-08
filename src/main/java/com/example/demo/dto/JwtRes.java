package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtRes {
    private String accessToken;
    private String refreshToken;
    private String fullName;
    private String role;
    private String type = "Bearer";
}

