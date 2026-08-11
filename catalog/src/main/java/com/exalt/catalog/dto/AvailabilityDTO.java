package com.exalt.catalog.dto;

/**
 * A record representing the minimal availability info another service needs
 * about an item/copy - deliberately doesn't expose the full LibraryItem.
 * @param itemId
 * @param online true if this is an online item (always available, no copies)
 * @param copyId null when online is true
 * @param copyAvailable irrelevant when online is true
 * @author Mohammad Rimawi
 */
public record AvailabilityDTO(
        String itemId,
        boolean online,
        String copyId,
        boolean copyAvailable
) {}