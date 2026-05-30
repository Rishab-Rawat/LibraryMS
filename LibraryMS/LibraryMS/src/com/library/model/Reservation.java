package com.library.model;

import java.time.LocalDate;

public class Reservation {

    public enum ReservationStatus {
        PENDING,
        FULFILLED,
        CANCELLED
    }

    private String reservationId;
    private String patronId;
    private String isbn;
    private LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(String reservationId, String patronId, String isbn, LocalDate reservationDate) {
        this.reservationId = reservationId;
        this.patronId = patronId;
        this.isbn = isbn;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.PENDING;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public boolean isPending() {
        return status == ReservationStatus.PENDING;
    }

    @Override
    public String toString() {
        return "Reservation [id=" + reservationId + ", patron=" + patronId
                + ", isbn=" + isbn + ", date=" + reservationDate + ", status=" + status + "]";
    }
}
