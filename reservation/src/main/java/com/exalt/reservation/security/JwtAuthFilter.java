package com.exalt.reservation.security;

import com.exalt.reservation.services.JwtServices;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * runs once per request - reads the Authorization header, validates the JWT,
 * and if valid, authenticates the request in Spring Security's context
 * builds the principal purely from JWT claims - no database lookup, since this
 * service doesn't own user/borrower data
 * @author Mohammad Rimawi
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtServices jwtService; // Defines the jwt services

    /**
     * constructor injection
     * @param jwtService
     */
    public JwtAuthFilter(JwtServices jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Intercepts incoming HTTP requests to validate JWT bearer tokens.
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtService.isValid(token)) {
                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);
                String borrowerId = jwtService.extractBorrowerId(token);

                AuthenticatedUser principal = new AuthenticatedUser(email, role, borrowerId);
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}