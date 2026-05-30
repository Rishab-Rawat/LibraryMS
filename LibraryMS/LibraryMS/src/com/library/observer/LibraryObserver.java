package com.library.observer;

public interface LibraryObserver {
    void onBookAvailable(String isbn, String title);
    void onBookCheckedOut(String isbn, String patronId);
    void onBookReturned(String isbn, String patronId);
    void onReservationFulfilled(String reservationId, String patronId, String isbn);
}
