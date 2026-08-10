package com.exalt.catalog.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * A record representing the Data Transfer Object for an author.
 * @param name the name of the author
 * @param nationality the nationality of the author
 * @param birthDate the birthdate of an author
 * @author Mohammad Rimawi
 */
public record AuthorDTO(
        @NotBlank(message = "Author name is required")
        @Size(min = 2, max = 100, message = "Author name must be between 2 and 100 characters")
        String name,

        @Size(max = 100, message = "Nationality must not exceed 100 characters")
        String nationality,

        @PastOrPresent(message = "Birth date must be in the past or present")
        LocalDate birthDate
) {
    /**
     * compact constructor - trims name and nationality automatically instead of
     * rejecting values with leading/trailing whitespace
     */
    public AuthorDTO {
        if (name != null) {
            name = name.trim();
        }
        if (nationality != null) {
            nationality = nationality.trim();
        }
    }
}