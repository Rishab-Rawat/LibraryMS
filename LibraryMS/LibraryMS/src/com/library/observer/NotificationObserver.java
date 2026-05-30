package com.library.observer;

import com.library.logging.LibraryLogger;

public class NotificationObserver implements LibraryObserver {

    private LibraryLogger logger = LibraryLogger.getInstance();
    private String name;

    public NotificationObserver(String name) {
        this.name = name;
    }

    @Override
    public void onBookAvailable(String isbn, String title) {
        logger.info("[" + name + "] Book is now available: " + title + " (ISBN: " + isbn + ")");
    }

    @Override
    public void onBookCheckedOut(String isbn, String patronId) {
        logger.info("[" + name + "] Book checked out - ISBN: " + isbn + " by patron: " + patronId);
    }

    @Override
    public void onBookReturned(String isbn, String patronId) {
        logger.info("[" + name + "] Book returned - ISBN: " + isbn + " by patron: " + patronId);
    }

    @Override
    public void onReservationFulfilled(String reservationId, String patronId, String isbn) {
        logger.info("[" + name + "] Reservation fulfilled - patron: " + patronId + " can now pick up ISBN: " + isbn);
    }
}
