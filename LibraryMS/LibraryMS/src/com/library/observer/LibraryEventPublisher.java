package com.library.observer;

public interface LibraryEventPublisher {
    void registerObserver(LibraryObserver observer);
    void removeObserver(LibraryObserver observer);
    void notifyBookAvailable(String isbn, String title);
    void notifyBookCheckedOut(String isbn, String patronId);
    void notifyBookReturned(String isbn, String patronId);
    void notifyReservationFulfilled(String reservationId, String patronId, String isbn);
}
