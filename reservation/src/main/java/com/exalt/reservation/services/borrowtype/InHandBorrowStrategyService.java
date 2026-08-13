package com.exalt.reservation.services.borrowtype;

import com.exalt.reservation.exceptions.unavailable.ItemUnavailableException;
import com.exalt.reservation.models.reservations.Reservation;
import com.exalt.reservation.models.reservations.ReservationStatus;
import com.exalt.reservation.services.CatalogClient;
import com.exalt.reservation.services.strategies.BorrowStrategy;
import org.springframework.stereotype.Component;

/**
 * strategy for borrowing a physical item in hand
 * delegates all copy-state changes to the Catalog service, since this service
 * doesn't own that data
 * @author Mohammad Rimawi
 */
@Component
public class InHandBorrowStrategyService implements BorrowStrategy {
    private final CatalogClient catalogClient;

    /**
     * constructor injection
     * @param catalogClient
     */
    public InHandBorrowStrategyService(CatalogClient catalogClient) {
        this.catalogClient = catalogClient;
    }

    /**
     * activates an existing reservation - marks the copy unavailable in Catalog
     * @param reservation
     * @return the activated reservation
     */
    @Override
    public Reservation activate(Reservation reservation) {
        if (!isCopyAvailable(reservation.getItemId(), reservation.getCopyId())) {
            throw new ItemUnavailableException("This copy is not available");
        }

        catalogClient.setCopyAvailability(reservation.getItemId(), reservation.getCopyId(), false);
        reservation.setStatus(ReservationStatus.ACTIVE);
        return reservation;
    }

    /**
     * the borrowing strategy for a type of borrowing
     * @param reservation
     * @return the activated reservation
     */
    @Override
    public Reservation borrow(Reservation reservation) {
        return activate(reservation);
    }

    /**
     * returns the item - marks the copy available again in Catalog
     * @param reservation
     */
    @Override
    public void returnItem(Reservation reservation) {
        catalogClient.setCopyAvailability(reservation.getItemId(), reservation.getCopyId(), true);
    }

    /**
     * checks whether a specific copy is currently available, via Catalog
     * @param itemId
     * @param copyId
     * @return
     */
    @Override
    public boolean isCopyAvailable(String itemId, String copyId) {
        return catalogClient.getAvailability(itemId, copyId).copyAvailable();
    }
}