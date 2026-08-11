package com.exalt.reservation.services.borrowtype;

import com.exalt.reservation.models.reservations.Reservation;
import com.exalt.reservation.models.reservations.ReservationStatus;
import com.exalt.reservation.services.strategies.BorrowStrategy;
import org.springframework.stereotype.Component;

/**
 * strategy for borrowing online items - always available, no copy tracking needed
 * @author Mohammad Rimawi
 */
@Component
public class OnlineBorrowStrategyService implements BorrowStrategy {

    /**
     * activates the reservation immediately - online items have nothing to check
     * @param reservation
     * @return the activated reservation
     */
    @Override
    public Reservation activate(Reservation reservation) {
        reservation.setStatus(ReservationStatus.ACTIVE);
        return reservation;
    }

    /**
     * the borrowing strategy for online items - same as activation, no waiting involved
     * @param reservation
     * @return the activated reservation
     */
    @Override
    public Reservation borrow(Reservation reservation) {
        return activate(reservation);
    }

    /**
     * returns the item - a no-op for online items, since there's no copy to release
     * @param reservation
     */
    @Override
    public void returnItem(Reservation reservation) {
        // always available - nothing to release
    }

    /**
     * checks availability - online items are always available, no copy tracking applies
     * @param itemId
     * @param copyId
     * @return always true
     */
    @Override
    public boolean isCopyAvailable(String itemId, String copyId) {
        return true;
    }
}