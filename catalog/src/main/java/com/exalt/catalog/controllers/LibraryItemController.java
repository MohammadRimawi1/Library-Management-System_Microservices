package com.exalt.catalog.controllers;

import com.exalt.catalog.dto.LibraryItemDTO;
import com.exalt.catalog.dto.SetAvailabilityDTO;
import com.exalt.catalog.models.libraryitems.LibraryItem;
import com.exalt.catalog.services.LibraryItemServices;
import com.exalt.catalog.util.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * a library item controller that gets a request from the client, does a specific job then returns the response
 * @author Mohammad Rimawi
 */
@RestController
@RequestMapping("/api/library-items")
public class LibraryItemController {
    private final LibraryItemServices libraryItemServices; // Defines the library item services

    /**
     * constructor injection
     * @param libraryItemServices
     */
    public LibraryItemController(LibraryItemServices libraryItemServices) {
        this.libraryItemServices = libraryItemServices;
    }

    /**
     * a method for fetching all the library items
     * exists on: /api/library-items
     * @return
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(200, libraryItemServices.getAllItems()));
    }

    /**
     * a method for fetching a specific library-item
     * exists on: /api/library-items/{id}
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable String id) {
        LibraryItem libraryItem = libraryItemServices.findItemById(id);
        return ResponseEntity.ok(ApiResponse.success(200, libraryItem));
    }

    /**
     * a method for fetching availability info for an item
     * exists on: /api/library-items/{itemId}/availability?copyId={copyId}
     * @param itemId
     * @param copyId required for physical items
     * @return
     */
    @GetMapping("/{itemId}/availability")
    public ResponseEntity<Map<String, Object>> getAvailability(@PathVariable String itemId, @RequestParam(required = false) String copyId) {
        return ResponseEntity.ok(ApiResponse.success(200, libraryItemServices.getAvailability(itemId, copyId)));
    }

    /**
     * a method for creating a library item
     * exists on: /api/library-items
     * @param libraryItemDTO
     * @return
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody LibraryItemDTO libraryItemDTO) {
        LibraryItem item = libraryItemServices.createItem(libraryItemDTO);

        return ResponseEntity.status(201).body(ApiResponse.success(201, item));
    }

    /**
     * a method for updating a specific copy's availability - called internally by the Reservation service
     * exists on: /api/library-items/{itemId}/copies/{copyId}/availability
     * @param itemId
     * @param copyId
     * @param dto
     * @return
     */
    @PatchMapping("/{itemId}/copies/{copyId}/availability")
    public ResponseEntity<Map<String, Object>> setCopyAvailability(@PathVariable String itemId, @PathVariable String copyId, @RequestBody SetAvailabilityDTO dto) {
        libraryItemServices.setCopyAvailability(itemId, copyId, dto.available());
        return ResponseEntity.ok(ApiResponse.success(200, Map.of("updated", true)));
    }
}