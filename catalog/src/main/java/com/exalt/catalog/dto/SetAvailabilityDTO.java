package com.exalt.catalog.dto;

/**
 * A record representing a request to update a specific copy's availability.
 * @param available
 * @author Mohammad Rimawi
 */
public record SetAvailabilityDTO(boolean available) {}