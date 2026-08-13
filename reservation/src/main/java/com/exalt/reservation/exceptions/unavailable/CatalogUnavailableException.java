package com.exalt.reservation.exceptions.unavailable;

/**
 * a class that throws an unchecked exception if the catalog is unavailable
 * @author Mohammad Rimawi
 */
public class CatalogUnavailableException extends RuntimeException {
    /**
     * a parameterized constructor to define the message that comes from the parent class
     * @param message
     */
    public CatalogUnavailableException(String message) {
        super(message);
    }
}
