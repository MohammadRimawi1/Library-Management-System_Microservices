package com.exalt.reservation.dto;

/**
 * A record representing the minimal view of a library item and one of its copies
 * that this service needs - fetched from the Catalog service, never owned locally.
 * @param itemId
 * @param online true if this item is an online item (always available, no copies)
 * @param copyId null when online is true
 * @param copyAvailable irrelevant when online is true
 * @author Mohammad Rimawi
 */
public record ItemAvailabilityDTO(
        String itemId,
        boolean online,
        String copyId,
        boolean copyAvailable
) {}