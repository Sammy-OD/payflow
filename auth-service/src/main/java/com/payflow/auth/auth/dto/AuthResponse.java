package com.payflow.auth.auth.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,   // always "Bearer"
        long expiresIn,     // seconds until the access token expires
        UserResponse user
) {

    public static AuthResponse bearer(String accessToken, long expiresIn, UserResponse user) {
        return new AuthResponse(accessToken, "Bearer", expiresIn, user);
    }
}