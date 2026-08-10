package com.exalt.catalog.models.libraryitems.onlineitems;

import com.exalt.catalog.models.libraryitems.LibraryItem;

/**
 * A class representing the online item that exists in the library as an online object
 * @author Mohammad Rimawi
 */
public class OnlineItem extends LibraryItem {

    /**
     * A Default constructor that calls the LibraryItem constructor
     */
    public OnlineItem() {
        super();
    }

    @Override
    public String toString() {
        return "Online Item {" +
                "id=" + getId() +
                ", title='" + getTitle() + '\'' +
                ", author=" + getAuthor() +
                ", isAvailable=" + isAvailable() +
                '}';
    }
}
