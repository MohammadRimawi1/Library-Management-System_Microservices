package com.exalt.catalog.security;

import com.exalt.catalog.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * returns a clean 403 JSON body when the caller is identified but lacks the required role
 * @author Mohammad Rimawi
 */
@Component
public class HeaderAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Handles authorization failures by returning a clean 403 JSON response.
     * This handler is invoked when the caller has been successfully authenticated but does not have the required role or authority
     * to access the requested resource.
     * The response contains a standardized {@link ApiResponse} body with the HTTP status, error description, and the original access-denied message.
     * @param request the current HTTP request
     * @param response the HTTP response used to return the 403 error
     * @param accessDeniedException the exception containing the reason access to the resource was denied
     * @throws IOException if an error occurs while writing the JSON response
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        var body = ApiResponse.error(403, "Forbidden", accessDeniedException.getMessage());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}