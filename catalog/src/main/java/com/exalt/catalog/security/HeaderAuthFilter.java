package com.exalt.catalog.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * trusts identity forwarded by the API Gateway via headers, instead of validating a JWT itself.
 * the gateway is the only thing that ever sees/validates the raw token - this service only
 * ever sees X-User-Email / X-User-Role, already verified upstream.
 * @author Mohammad Rimawi
 */
@Component
public class HeaderAuthFilter extends OncePerRequestFilter {

    /**
     * Extracts the authenticated user's identity and role from the headers
     * forwarded by the API Gateway and stores them in the Spring Security context.
     *
     * This filter trusts the identity information provided by the gateway, which
     * is responsible for validating the original JWT. If both the user email and
     * role headers are present, an authenticated
     * {@link UsernamePasswordAuthenticationToken} is created and assigned to the
     * current security context.
     *
     * The request is then forwarded to the next filter in the chain regardless of
     * whether authentication information was found.
     *
     * @param request the current HTTP request containing the forwarded identity headers
     * @param response the current HTTP response
     * @param filterChain the filter chain used to continue request processing
     * @throws ServletException if an error occurs while processing the request
     * @throws IOException if an I/O error occurs while processing the request
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String email = request.getHeader("X-User-Email");
        String role = request.getHeader("X-User-Role");

        if (email != null && role != null) {
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            var authentication = new UsernamePasswordAuthenticationToken(email, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}