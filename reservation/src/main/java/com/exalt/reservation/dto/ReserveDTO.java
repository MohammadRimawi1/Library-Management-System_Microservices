package com.exalt.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * A record representing the Data Transfer Object for a reservation.
 * @author Mohammad Rimawi
 * @param itemId
 * @param copyId
 */
public record ReserveDTO(
        @NotBlank(message = "ItemId is required")
        @Pattern(regexp = "^[0-9a-fA-F]{24}$", message = "ItemId must be valid")
        String itemId,

        @NotBlank(message = "CopyId is required")
        String copyId
) {}