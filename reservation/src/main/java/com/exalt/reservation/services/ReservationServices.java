package com.exalt.reservation.services;

import com.exalt.reservation.dto.ItemAvailabilityDTO;
import com.exalt.reservation.exceptions.notfound.ReservationNotFoundException;
import com.exalt.reservation.models.reservations.Reservation;
import com.exalt.reservation.models.reservations.ReservationStatus;
import com.exalt.reservation.repositories.ReservationRepository;
import com.exalt.reservation.services.factory.BorrowStrategyFactory;
import com.exalt.reservation.services.operations.ReservationOperations;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * a class representing the services for the reservations
 * implements the interface ReservationOperations
 * @author Mohammad Rimawi
 */
@Service
public class ReservationServices implements ReservationOperations {
    private final ReservationRepository reservationRepository; // defines the reservation repository
    private final CatalogClient catalogClient; // defines the client used to query/update item availability on Catalog
    private final BorrowStrategyFactory borrowStrategyFactory; // defines the factory used to resolve the correct borrow strategy

    /**
     * constructor injection
     * @param reservationRepository
     * @param catalogClient
     * @param borrowStrategyFactory
     */
    public ReservationServices(
            ReservationRepository reservationRepository,
            CatalogClient catalogClient,
            BorrowStrategyFactory borrowStrategyFactory
    ) {
        this.reservationRepository = reservationRepository;
        this.catalogClient = catalogClient;
        this.borrowStrategyFactory = borrowStrategyFactory;
    }

    /**
     * fetches every reservation in the system
     * @return
     */
    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    /**
     * fetches a specific reservation by its id
     * @param id
     * @return
     * @throws ReservationNotFoundException if no reservation exists with that id
     */
    @Override
    public Reservation findReservationById(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation was not found"));
    }

    /**
     * finds the currently active reservation for a given borrower, item, and copy
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return
     * @throws ReservationNotFoundException if no active reservation matches
     */
    @Override
    public Reservation findActiveReservation(String borrowerId, String itemId, String copyId) {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservations.stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.ACTIVE &&
                        reservation.getBorrowerId().equals(borrowerId) &&
                        reservation.getItemId().equals(itemId) &&
                        copyId.equals(reservation.getCopyId()))
                .findFirst()
                .orElseThrow(() -> new ReservationNotFoundException("Active reservation doesn't exist"));
    }

    /**
     * lets a borrower reserve a specific copy of an item. asks Catalog synchronously
     * whether the item is online (rejected - always available) and whether the
     * specific copy is currently available (activates immediately vs queues as PENDING)
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return the created reservation
     */
    @Override
    public Reservation reserve(String borrowerId, String itemId, String copyId) {
        ItemAvailabilityDTO availability = catalogClient.getAvailability(itemId, copyId);

        if (availability.online()) {
            throw new IllegalArgumentException("Online items cannot be reserved — they are always available");
        }

        Reservation reservation = new Reservation();
        reservation.setItemId(itemId);
        reservation.setBorrowerId(borrowerId);
        reservation.setStartDate(new Date());
        reservation.setCopyId(copyId);

        if (availability.copyAvailable()) {
            borrowStrategyFactory.resolve(false).activate(reservation);
            reservation.setDueDate(new Date());
        }

        reservationRepository.save(reservation);
        return reservation;
    }

    /**
     * finds the oldest PENDING reservation waiting on a specific copy
     * @param itemId
     * @param copyId
     * @return
     * @throws ReservationNotFoundException if no reservation is waiting on that copy
     */
    @Override
    public Reservation findNextWaitingReservation(String itemId, String copyId) {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservations.stream()
                .filter(reservation -> reservation.getItemId().equals(itemId) &&
                        copyId.equals(reservation.getCopyId()) &&
                        reservation.getStatus() == ReservationStatus.PENDING)
                .min(Comparator.comparing(Reservation::getStartDate))
                .orElseThrow(() -> new ReservationNotFoundException("No pending reservation for this copy"));
    }

    /**
     * checks whether an ACTIVE reservation has passed its due date, and if so,
     * flips its status to EXPIRED
     * @param reservation
     */
    @Override
    public void checkAndHandleExpiration(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.ACTIVE
                && reservation.getEndDate() != null
                && new Date().after(reservation.getEndDate())) {

            reservation.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);
        }
    }

    /**
     * closes an active reservation so the copy becomes available again in Catalog,
     * and promotes the next pending reservation for that same copy (if any) to ACTIVE
     * @param reservation
     */
    @Override
    public void closeReservation(Reservation reservation) {
        reservation.setStatus(ReservationStatus.RETURNED);
        borrowStrategyFactory.resolve(false).returnItem(reservation);
        reservationRepository.save(reservation);

        Reservation next = findNextWaitingReservationOrNull(reservation.getItemId(), reservation.getCopyId());
        if (next != null) {
            borrowStrategyFactory.resolve(false).activate(next);
            next.setDueDate(new Date());
            reservationRepository.save(next);
        }
    }

    /**
     * returns a borrowed item - finds the matching active reservation and closes it
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return true once the return has been processed
     */
    @Override
    public boolean returnItem(String borrowerId, String itemId, String copyId) {
        Reservation reservation = findActiveReservation(borrowerId, itemId, copyId);
        closeReservation(reservation);
        return true;
    }

    /**
     * fetches every reservation belonging to a specific borrower
     * @param borrowerId
     * @return
     */
    @Override
    public List<Reservation> findReservationsByBorrower(String borrowerId) {
        return reservationRepository.findByBorrowerId(borrowerId);
    }

    /**
     * a helper for finding the next waiting reservation for a copy, returning
     * null instead of throwing when there isn't one - used so closeReservation
     * doesn't need to catch an exception just to check "is anyone waiting"
     * @param itemId
     * @param copyId
     * @return
     */
    private Reservation findNextWaitingReservationOrNull(String itemId, String copyId) {
        if (copyId == null) return null;
        try {
            return findNextWaitingReservation(itemId, copyId);
        } catch (ReservationNotFoundException e) {
            return null;
        }
    }
}