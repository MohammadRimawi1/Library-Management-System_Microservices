package com.exalt.reservation.services.operations;

import com.exalt.reservation.exceptions.notfound.ReservationNotFoundException;
import com.exalt.reservation.models.reservations.Reservation;

import java.util.List;

/**
 * an interface representing the operations for a Reservation in a library
 * implemented inside ReservationServices
 * @author Mohammad Rimawi
 */
public interface ReservationOperations {

    /**
     * fetches every reservation in the system - intended for librarians
     * @return
     */
    List<Reservation> getAllReservations();

    /**
     * fetches a specific reservation by its id
     * @param id
     * @return
     * @throws ReservationNotFoundException if no reservation exists with that id
     */
    Reservation findReservationById(String id);

    /**
     * finds the currently active reservation for a given borrower, item, and copy
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return
     * @throws ReservationNotFoundException if no active reservation matches
     */
    Reservation findActiveReservation(String borrowerId, String itemId, String copyId);

    /**
     * lets a borrower reserve a specific copy of an item - activates it immediately
     * if the copy is available, otherwise queues it as PENDING
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return the created reservation
     */
    Reservation reserve(String borrowerId, String itemId, String copyId);

    /**
     * finds the oldest PENDING reservation waiting on a specific copy
     * @param itemId
     * @param copyId
     * @return
     * @throws ReservationNotFoundException if no reservation is waiting on that copy
     */
    Reservation findNextWaitingReservation(String itemId, String copyId);

    /**
     * checks whether an ACTIVE reservation has passed its due date, and if so,
     * flips its status to EXPIRED
     * @param reservation
     */
    void checkAndHandleExpiration(Reservation reservation);

    /**
     * closes an active reservation, releases the copy back to Catalog, and
     * promotes the next pending reservation for that copy (if any) to ACTIVE
     * @param reservation
     */
    void closeReservation(Reservation reservation);

    /**
     * returns a borrowed item - finds the matching active reservation and closes it
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return true once the return has been processed
     */
    boolean returnItem(String borrowerId, String itemId, String copyId);

    /**
     * fetches every reservation belonging to a specific borrower
     * @param borrowerId
     * @return
     */
    List<Reservation> findReservationsByBorrower(String borrowerId);
}