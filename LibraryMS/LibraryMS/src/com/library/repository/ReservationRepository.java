package com.library.repository;

import com.library.model.Reservation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ReservationRepository {

    private Map<String, Reservation> reservations = new HashMap<>();

    public void save(Reservation reservation) {
        reservations.put(reservation.getReservationId(), reservation);
    }

    public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(reservations.get(reservationId));
    }

    public List<Reservation> findAll() {
        return new ArrayList<>(reservations.values());
    }

    public List<Reservation> findPendingByIsbn(String isbn) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getIsbn().equals(isbn) && r.isPending()) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Reservation> findByPatronId(String patronId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getPatronId().equals(patronId)) {
                result.add(r);
            }
        }
        return result;
    }

    public boolean hasPendingReservation(String patronId, String isbn) {
        for (Reservation r : reservations.values()) {
            if (r.getPatronId().equals(patronId) && r.getIsbn().equals(isbn) && r.isPending()) {
                return true;
            }
        }
        return false;
    }
}
