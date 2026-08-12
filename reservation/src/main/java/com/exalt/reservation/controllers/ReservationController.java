package com.exalt.reservation.controllers;

import com.exalt.reservation.dto.ReserveDTO;
import com.exalt.reservation.models.reservations.Reservation;
import com.exalt.reservation.security.AuthenticatedUser;
import com.exalt.reservation.services.ReservationServices;
import com.exalt.reservation.util.ApiResponse;
import com.exalt.reservation.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Map;

/**
 * a reservation controller that gets a request from the client, does a specific job then returns the response
 * @author Mohammad Rimawi
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationServices reservationServices; // defines the reservation services

    /**
     * constructor injection
     * @param reservationServices
     */
    public ReservationController(ReservationServices reservationServices) {
        this.reservationServices = reservationServices;
    }

    /**
     * A method for fetching reservations - librarians see all reservations,
     * borrowers only see their own
     * exists on: /api/reservations
     * @return
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        AuthenticatedUser currentUser = SecurityUtils.getCurrentUser();

        if (currentUser.role().equals("LIBRARIAN")) {
            return ResponseEntity.ok(ApiResponse.success(200, reservationServices.getAllReservations()));
        }

        List<Reservation> ownReservations = reservationServices.findReservationsByBorrower(currentUser.borrowerId());
        return ResponseEntity.ok(ApiResponse.success(200, ownReservations));
    }

    /**
     * a method for fetching a specific reservation based on a specific id
     * exists on: /api/reservations/{id}
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable String id) {
        Reservation reservation = reservationServices.findReservationById(id);
        reservationServices.checkAndHandleExpiration(reservation);
        return ResponseEntity.ok(ApiResponse.success(200, reservation));
    }

    /**
     * a method for fetching active reservations
     * exists on: /api/reservations/active?borrowerId={id}&itemId={id}&copyId={id}
     * @param borrowerId
     * @param itemId
     * @param copyId
     * @return
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> findActive(@RequestParam String borrowerId, @RequestParam String itemId, @RequestParam String copyId) {
        Reservation reservation = reservationServices.findActiveReservation(borrowerId, itemId, copyId);
        return ResponseEntity.ok(ApiResponse.success(200, reservation));
    }

    /**
     * A method for fetching the reservations for a specific borrower
     * @param borrowerId
     * @return
     */
    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<Map<String, Object>> findReservationByBorrower(@PathVariable String borrowerId) {
        List<Reservation> reservations = reservationServices.findReservationsByBorrower(borrowerId);
        return ResponseEntity.ok(ApiResponse.success(200, reservations));
    }

    /**
     * a method for creating a serving request for a reservation
     * exists on: /api/reservations
     * @param reserveDTO
     * @return
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> reserve(@Valid @RequestBody ReserveDTO reserveDTO) {
        AuthenticatedUser currentUser = SecurityUtils.getCurrentUser();
        Reservation reservation = reservationServices.reserve(currentUser.borrowerId(), reserveDTO.itemId(), reserveDTO.copyId());

        return ResponseEntity.status(201).body(ApiResponse.success(201, reservation));
    }

    /**
     * a method for returning an item after being reserved
     * exists on: /api/reservations/return
     * @param reserveDTO
     * @return
     */
    @PostMapping("/return")
    public ResponseEntity<Map<String, Object>> returnItem(@Valid @RequestBody ReserveDTO reserveDTO) {
        AuthenticatedUser currentUser = SecurityUtils.getCurrentUser();
        boolean closed = reservationServices.returnItem(currentUser.borrowerId(), reserveDTO.itemId(), reserveDTO.copyId());

        return ResponseEntity.ok(ApiResponse.success(200, Map.of("returned", closed)));
    }
}