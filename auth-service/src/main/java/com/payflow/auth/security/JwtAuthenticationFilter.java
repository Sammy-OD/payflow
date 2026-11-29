package com.payflow.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Turns a valid "Authorization: Bearer <token>" header into a logged-in user for this request.
 * It never rejects a request itself: no token or a bad token just leaves the request anonymous,
 * and the authorization rules in SecurityConfig decide what happens next.
 *
 * Not a @Component on purpose: Spring Boot would also register it as a plain servlet filter,
 * so it would run twice. SecurityConfig creates it with new.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. No bearer token: carry on as an anonymous request
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Check the token (expired, forged or malformed all come back empty)
        String token = header.substring(BEARER_PREFIX.length()).trim();

        // 3. Valid: record who this request belongs to
        jwtService.verify(token).ifPresent(user -> {
            var authentication = new UsernamePasswordAuthenticationToken(
                    user,                                                     // principal
                    null,                                                     // no credentials kept
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.role())) // e.g. ROLE_USER
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        });

        // 4. Always continue, valid token or not
        chain.doFilter(request, response);
    }
}