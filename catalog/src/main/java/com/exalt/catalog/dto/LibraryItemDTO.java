package com.exalt.catalog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

/**
 * A record representing the Data Transfer Object for a LibraryItem.
 * @param type the type of the library item
 * @param title the title of the library item
 * @param numOfCopies the number of copies (only for physical items)
 * @param description the description of the library item
 * @param language the language of the library item
 * @param image the image of the library item
 * @param author the author information
 * @author Mohammad Rimawi
 */
public record LibraryItemDTO(
        @NotBlank(message = "Type is required")
        @Pattern(regexp = "BookPhysical|StoryPhysical|BookOnline|StoryOnline",
                message = "Type must be one of: BookPhysical, StoryPhysical, BookOnline, StoryOnline")
        String type,

        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        String title,

        @Min(value = 0, message = "Number of copies must be at least 0")
        @Max(value = 1000, message = "Number of copies must not exceed 1000")
        Integer numOfCopies,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @Size(min = 2, max = 50, message = "Language must be between 2 and 50 characters")
        String language,

        @Size(min = 1, max = 50, message = "Edition must be between 1 and 50 characters")
        String edition,

        @Size(max = 700, message = "Image path/URL must not exceed 700 characters")
        String image,

        @NotNull(message = "Author is required")
        @Valid
        AuthorDTO author
) {
    /**
     * compact constructor - trims title and description automatically instead of
     * rejecting values with leading/trailing whitespace
     */
    public LibraryItemDTO {
        if (title != null) {
            title = title.trim();
        }
        if (description != null) {
            description = description.trim();
        }
        if (language != null) {
            language = language.trim();
        }
        if (edition != null) {
            edition = edition.trim();
        }
        if (image != null) {
            image = image.trim();
        }
    }
}