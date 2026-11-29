package com.payflow.auth.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Settings under payflow.jwt in application.yml.
 * Spring checks the rules at startup, so a missing secret stops the app straight away.
 */
@Validated
@ConfigurationProperties(prefix = "payflow.jwt")
public record JwtProperties(

        @NotBlank
        String secret,          // payflow.jwt.secret, from JWT_SECRET

        String issuer,          // payflow.jwt.issuer

        Duration accessTokenTtl // payflow.jwt.access-token-ttl: "15m" becomes 15 minutes
) {
}