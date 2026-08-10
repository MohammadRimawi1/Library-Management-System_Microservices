package com.exalt.catalog.config;

import com.exalt.catalog.security.HeaderAccessDeniedHandler;
import com.exalt.catalog.security.HeaderAuthEntryPoint;
import com.exalt.catalog.security.HeaderAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * security config for the Catalog microservice - trusts identity headers forwarded by the
 * API Gateway rather than validating a JWT itself (the gateway is the only JWT-validating
 * component in the system)
 * @author Mohammad Rimawi
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final HeaderAuthFilter headerAuthFilter;
    private final HeaderAuthEntryPoint headerAuthEntryPoint;
    private final HeaderAccessDeniedHandler headerAccessDeniedHandler;

    /**
     * Creates the security configuration with the required security components.
     * @param headerAuthFilter filter responsible for extracting and authenticating the identity headers forwarded by the API Gateway
     * @param headerAuthEntryPoint handler used when authentication is required but the request is not authenticated
     * @param headerAccessDeniedHandler handler used when an authenticated user * does not have sufficient permissions
     */
    public SecurityConfig(HeaderAuthFilter headerAuthFilter, HeaderAuthEntryPoint headerAuthEntryPoint,
                          HeaderAccessDeniedHandler headerAccessDeniedHandler) {
        this.headerAuthFilter = headerAuthFilter;
        this.headerAuthEntryPoint = headerAuthEntryPoint;
        this.headerAccessDeniedHandler = headerAccessDeniedHandler;
    }

    /**
     * Configures the Spring Security filter chain for the Catalog microservice.
     * The application is configured as stateless and disables CSRF because authentication is handled through request headers rather than sessions.
     * The {@link HeaderAuthFilter} is executed before Spring Security's standard username/password authentication filter.
     * Creating library items requires the {@code LIBRARIAN} role, while all other requests require an authenticated user.
     * @param http the {@link HttpSecurity} instance used to configure web security
     * @return the configured {@link SecurityFilterChain} * @throws Exception if the security configuration cannot be built
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(headerAuthEntryPoint)
                        .accessDeniedHandler(headerAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/library-items").hasRole("LIBRARIAN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(headerAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}