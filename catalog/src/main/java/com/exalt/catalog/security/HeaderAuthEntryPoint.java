package com.exalt.catalog.security;

import com.exalt.catalog.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * returns a clean 401 JSON body when a request has no identity headers at all -
 * this shouldn't normally happen if the gateway is doing its job, but this service
 * doesn't blindly trust that it always will
 * @author Mohammad Rimawi
 */
@Component
public class HeaderAuthEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Handles authentication failures by returning a clean 401 JSON response.
     * This handler is invoked when a request reaches the service without valid identity information.
     * Although the API Gateway is responsible for authentication, this service does not blindly trust that the gateway
     * always provides the required identity headers.
     * @param request the current HTTP request
     * @param response the HTTP response used to return the 401 error
     * @param authException the exception containing the authentication failure
     * @throws IOException if an error occurs while writing the JSON response
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        var body = ApiResponse.error(401, "Unauthorized", "Authentication is required to access this resource");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}