package com.exalt.catalog.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * authenticates trusted internal service-to-service calls via a shared secret header,
 * completely separate from user-facing JWT authentication - a valid key grants ROLE_SERVICE only
 * @author Mohammad Rimawi
 */
@Component
public class InternalServiceAuthFilter extends OncePerRequestFilter {

    @Value("${catalog.internal-service-key}")
    private String internalServiceKey;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String providedKey = request.getHeader("X-Internal-Service-Key");

        if (providedKey != null && providedKey.equals(internalServiceKey)) {
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_SERVICE"));
            var authentication = new UsernamePasswordAuthenticationToken("internal-service", null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}