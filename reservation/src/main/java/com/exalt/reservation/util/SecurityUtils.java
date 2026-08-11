package com.exalt.reservation.util;

import com.exalt.reservation.security.AuthenticatedUser;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * a small helper for reading the currently authenticated caller's identity,
 * pulled straight from JWT claims via the security context
 * @author Mohammad Rimawi
 */
public class SecurityUtils {
    private SecurityUtils() {}

    /**
     * returns the currently authenticated caller
     * @return
     */
    public static AuthenticatedUser getCurrentUser() {
        return (AuthenticatedUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}