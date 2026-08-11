package com.exalt.reservation.services.strategies;

import com.exalt.reservation.models.reservations.Reservation;

/**
 * a strategy interface representing the different ways library items can be borrowed
 * @author Mohammad Rimawi
 */
public interface BorrowStrategy {

    /**
     * activates an existing reservation - hands the item over to the borrower
     * @param reservation
     * @return the activated reservation
     */
    Reservation activate(Reservation reservation);

    /**
     * the borrowing strategy for a type of borrowing
     * @param reservation
     * @return the activated reservation
     */
    Reservation borrow(Reservation reservation);

    /**
     * returns the item - needs the full reservation to know which copy to release
     * @param reservation
     */
    void returnItem(Reservation reservation);

    /**
     * checks whether a specific copy is currently available
     * @param itemId
     * @param copyId
     * @return
     */
    boolean isCopyAvailable(String itemId, String copyId);
}