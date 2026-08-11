package com.exalt.catalog.services;

import com.exalt.catalog.dto.AvailabilityDTO;
import com.exalt.catalog.dto.LibraryItemDTO;
import com.exalt.catalog.exceptions.ConflictException;
import com.exalt.catalog.exceptions.ItemNotFoundException;
import com.exalt.catalog.models.Author;
import com.exalt.catalog.models.libraryitems.LibraryItem;
import com.exalt.catalog.models.libraryitems.onlineitems.OnlineItem;
import com.exalt.catalog.models.libraryitems.physicalitems.Copy;
import com.exalt.catalog.models.libraryitems.physicalitems.PhysicalItem;
import com.exalt.catalog.repositories.LibraryItemRepository;
import com.exalt.catalog.services.factory.LibraryItemFactory;
import com.exalt.catalog.services.operations.LibraryItemOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * a class representing the services of the items
 * it implements the Library Item operations
 * @author Mohammad Rimawi
 */
@Service
public class LibraryItemServices implements LibraryItemOperations {

    private final LibraryItemRepository libraryItemRepository; // Defines the libraryItems repository

    /**
     * Constructor injection
     */
    public LibraryItemServices(LibraryItemRepository libraryItemRepository) {
        this.libraryItemRepository = libraryItemRepository;
    }

    /**
     * a method for returning all the library items
     * @return
     */
    @Override
    public List<LibraryItem> getAllItems() {
        return libraryItemRepository.findAll();
    }

    /**
     * a method for creating a library item from a validated request
     * @param libraryItemDTO
     * @return the created item or the updated physical item with new copies
     */
    @Override
    public LibraryItem createItem(LibraryItemDTO libraryItemDTO) {
        LibraryItem item = LibraryItemFactory.create(libraryItemDTO.type());

        validateOnlineItemUniqueness(libraryItemDTO, item);

        if (item instanceof PhysicalItem physicalItem) {
            Optional<PhysicalItem> existingUpdatedItem = handlePhysicalItemCopies(libraryItemDTO, physicalItem);
            if (existingUpdatedItem.isPresent()) {
                return existingUpdatedItem.get();
            }
        }

        item.setTitle(libraryItemDTO.title());
        item.setDescription(libraryItemDTO.description());
        item.setLanguage(libraryItemDTO.language());
        item.setEdition(libraryItemDTO.edition());
        item.setImage(libraryItemDTO.image());

        Author author = new Author();
        author.setName(libraryItemDTO.author().name());
        author.setNationality(libraryItemDTO.author().nationality());
        author.setBirthDate(libraryItemDTO.author().birthDate());
        item.setAuthor(author);

        return libraryItemRepository.save(item);
    }

    /**
     * a method used to print all the LibraryItems inside the items repository
     */
    @Override
    public List<LibraryItem> printAllItems() {
        return libraryItemRepository.findAll();
    }

    /**
     *  a method used to find a specific item based on its id
     * @param id
     * @return returns an item if it exists
     * @throws ItemNotFoundException if the item doesn't exist
     */
    @Override
    public LibraryItem findItemById(String id) {
        return libraryItemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Item was not found"));
    }

    /**
     * a method for checking if the item exists or not
     * @param id - represents the item id
     * @return - returns true or false based if it exists in the list or not
     */
    @Override
    public boolean itemExists(String id) {
        return libraryItemRepository.existsById(id);
    }

    /**
     * a method for checking all items if they have titles or not
     * @return - true if ALL items have titles, false if AT LEAST one doesn't have
     */
    @Override
    public boolean allItemsHaveTitles() {
        List<LibraryItem> items = libraryItemRepository.findAll();
        return items.stream() // this turns the items into a stream
                .noneMatch(item -> item == null || item.getTitle() == null || item.getTitle().trim().isEmpty());
    }

    /**
     * a method for sorting the items based on alphabetical ascending order
     * @return a list of sorted items
     */
    @Override
    public List<LibraryItem> sortItemsByTitle() {
        List<LibraryItem> items = libraryItemRepository.findAll();
        return items.stream() // this turns the items into a stream
                .sorted(Comparator.comparing(LibraryItem::getTitle)) //create a new sorted stream
                .collect(Collectors.toList()); //terminal operation to accumulate elements from a stream into a mutable container
    }

    /**
     * a method for checking if all the items are available or not
     * @return true if all are available, false if AT LEAST one isn't
     */
    @Override
    public boolean areAllItemsAvailable() {
        List<LibraryItem> items = libraryItemRepository.findAll();
        return items.stream() // this turns the items into a stream
                .allMatch(item -> item.isAvailable()); //check if all elements in the stream matches the condition
    }

    /**
     * a method for checking how many items exists in the items list
     * @return - the size as long
     */
    @Override
    public int getItemCount() {
        return (int) libraryItemRepository.count();
    }

    /**
     * a method for fetching availability info for an item - works for both online and physical items.
     * copyId is required for physical items, ignored for online items
     * @param itemId
     * @param copyId
     * @return
     * @throws ItemNotFoundException if the item/copy doesn't exist, or copyId is missing for a physical item
     */
    @Override
    public AvailabilityDTO getAvailability(String itemId, String copyId) {
        LibraryItem item = findItemById(itemId);

        if (item instanceof OnlineItem) {
            return new AvailabilityDTO(itemId, true, null, true);
        }

        if (!(item instanceof PhysicalItem physicalItem)) {
            throw new ItemNotFoundException("Unsupported item type");
        }

        if (copyId == null) {
            throw new ItemNotFoundException("copyId is required for physical items");
        }

        Copy copy = physicalItem.getCopies().stream()
                .filter(c -> c.getId().equals(copyId))
                .findFirst()
                .orElseThrow(() -> new ItemNotFoundException("Copy not found for this item"));

        return new AvailabilityDTO(itemId, false, copyId, copy.isAvailable());
    }

    /**
     * a method for updating a specific copy's availability
     * @param itemId
     * @param copyId
     * @param available
     */
    @Override
    public void setCopyAvailability(String itemId, String copyId, boolean available) {
        LibraryItem item = findItemById(itemId);

        if (!(item instanceof PhysicalItem physicalItem)) {
            throw new ItemNotFoundException("Item is not a physical item");
        }

        Copy copy = findCopyOrThrow(itemId, copyId);
        copy.setAvailable(available);
        physicalItem.setAvailable(physicalItem.getCopies().stream().anyMatch(Copy::isAvailable));

        libraryItemRepository.save(physicalItem);
    }

    /**
     * a helper for locating a specific copy on a physical item
     * @param itemId
     * @param copyId
     * @return
     * @throws ItemNotFoundException if the item isn't physical, or the copy doesn't exist
     */
    private Copy findCopyOrThrow(String itemId, String copyId) {
        LibraryItem item = findItemById(itemId);

        if (!(item instanceof PhysicalItem physicalItem)) {
            throw new ItemNotFoundException("Item is not a physical item");
        }

        return physicalItem.getCopies().stream()
                .filter(copy -> copy.getId().equals(copyId))
                .findFirst()
                .orElseThrow(() -> new ItemNotFoundException("Copy not found for this item"));
    }

    /**
     * a method for handling physical item copies creation or updating existing physical items
     * @param libraryItemDTO
     * @param physicalItem
     * @return an optional containing the existing physical item if updated, otherwise empty
     */
    private Optional<PhysicalItem> handlePhysicalItemCopies(LibraryItemDTO libraryItemDTO, PhysicalItem physicalItem) {
        var existingPhysicalItem = libraryItemRepository
                .findByTitleIgnoreCaseAndEditionIgnoreCaseAndAuthor_NameIgnoreCase(
                        libraryItemDTO.title(), libraryItemDTO.edition(), libraryItemDTO.author().name())
                .stream()
                .filter(PhysicalItem.class::isInstance)
                .map(PhysicalItem.class::cast)
                .findFirst();

        if (existingPhysicalItem.isPresent()) {
            PhysicalItem existingBook = existingPhysicalItem.get();
            addCopiesToExistingBook(existingBook, libraryItemDTO.numOfCopies());
            return Optional.of(libraryItemRepository.save(existingBook));
        }

        initializePhysicalCopies(libraryItemDTO, physicalItem);
        return Optional.empty();
    }

    /**
     * a method for appending new physical copies to an existing physical item sequentially
     * @param existingBook
     * @param copiesToAdd
     */
    private void addCopiesToExistingBook(PhysicalItem existingBook, Integer copiesToAdd) {
        if (copiesToAdd == null || copiesToAdd <= 0) {
            return;
        }

        List<Copy> currentCopies = existingBook.getCopies();
        if (currentCopies == null) {
            currentCopies = new ArrayList<>();
        }

        int startCopyNumber = currentCopies.stream()
                .mapToInt(Copy::getCopyNumber)
                .max()
                .orElse(0) + 1;

        for (int i = 0; i < copiesToAdd; i++) {
            currentCopies.add(new Copy(startCopyNumber + i));
        }

        existingBook.setCopies(currentCopies);
    }

    /**
     * a method for initializing physical copies if the item is a PhysicalItem
     * @param libraryItemDTO
     * @param item
     */
    private void initializePhysicalCopies(LibraryItemDTO libraryItemDTO, LibraryItem item) {
        if (item instanceof PhysicalItem physicalItem && libraryItemDTO.numOfCopies() != null) {
            List<Copy> copies = new ArrayList<>();
            for (int i = 1; i <= libraryItemDTO.numOfCopies(); i++) {
                copies.add(new Copy(i));
            }
            physicalItem.setCopies(copies);
        }
    }

    /**
     * a method for checking duplicate online items before creation
     * @param libraryItemDTO
     * @param item
     * @throws IllegalArgumentException if a matching online item already exists
     */
    private void validateOnlineItemUniqueness(LibraryItemDTO libraryItemDTO, LibraryItem item) {
        if (item instanceof OnlineItem) {
            List<LibraryItem> matches = libraryItemRepository
                    .findByTitleIgnoreCaseAndEditionIgnoreCaseAndAuthor_NameIgnoreCase(
                            libraryItemDTO.title(), libraryItemDTO.edition(), libraryItemDTO.author().name());

            boolean duplicateExists = matches.stream()
                    .anyMatch(existing -> existing.getClass().equals(item.getClass()));

            if (duplicateExists) {
                throw new ConflictException("An online item with this title, edition, and author already exists");
            }
        }
    }
}