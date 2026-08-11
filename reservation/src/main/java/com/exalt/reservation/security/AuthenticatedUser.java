package com.exalt.reservation.security;

/**
 * a lightweight representation of the currently authenticated caller,
 * built directly from JWT claims - no database lookup involved
 * @param email
 * @param role
 * @param borrowerId null for accounts with no linked borrower (e.g. ADMIN)
 * @author Mohammad Rimawi
 */
public record AuthenticatedUser(String email, String role, String borrowerId) {}