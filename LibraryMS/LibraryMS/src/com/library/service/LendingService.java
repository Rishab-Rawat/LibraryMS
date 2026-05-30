package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.exception.PatronNotFoundException;
import com.library.logging.LibraryLogger;
import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Patron;
import com.library.model.Reservation;
import com.library.observer.LibraryEventPublisher;
import com.library.observer.LibraryObserver;
import com.library.repository.BookRepository;
import com.library.repository.LendingRepository;
import com.library.repository.PatronRepository;
import com.library.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LendingService implements LibraryEventPublisher {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private LibraryLogger logger = LibraryLogger.getInstance();
    private BookRepository bookRepository;
    private PatronRepository patronRepository;
    private LendingRepository lendingRepository;
    private ReservationRepository reservationRepository;
    private List<LibraryObserver> observers;

    public LendingService(BookRepository bookRepository, PatronRepository patronRepository,
                          LendingRepository lendingRepository, ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.lendingRepository = lendingRepository;
        this.reservationRepository = reservationRepository;
        this.observers = new ArrayList<>();
    }

    @Override
    public void registerObserver(LibraryObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyBookAvailable(String isbn, String title) {
        for (LibraryObserver observer : observers) {
            observer.onBookAvailable(isbn, title);
        }
    }

    @Override
    public void notifyBookCheckedOut(String isbn, String patronId) {
        for (LibraryObserver observer : observers) {
            observer.onBookCheckedOut(isbn, patronId);
        }
    }

    @Override
    public void notifyBookReturned(String isbn, String patronId) {
        for (LibraryObserver observer : observers) {
            observer.onBookReturned(isbn, patronId);
        }
    }

    @Override
    public void notifyReservationFulfilled(String reservationId, String patronId, String isbn) {
        for (LibraryObserver observer : observers) {
            observer.onReservationFulfilled(reservationId, patronId, isbn);
        }
    }

    public LendingRecord checkoutBook(String patronId, String isbn) {
        return checkoutBook(patronId, isbn, DEFAULT_LOAN_DAYS);
    }

    public LendingRecord checkoutBook(String patronId, String isbn, int loanDays) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(isbn);
        }

        if (!patron.canBorrowMore()) {
            throw new BorrowLimitExceededException(patronId, patron.getMaxBorrowLimit());
        }

        String recordId = "LR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = checkoutDate.plusDays(loanDays);

        LendingRecord record = new LendingRecord(recordId, patronId, isbn, checkoutDate, dueDate, book.getBranchId());

        book.setStatus(Book.BookStatus.BORROWED);
        lendingRepository.save(record);
        patron.addToHistory(record);
        bookRepository.save(book);

        logger.info("Book checked out - ISBN: " + isbn + " by patron: " + patronId + ", due: " + dueDate);
        notifyBookCheckedOut(isbn, patronId);
        return record;
    }

    public LendingRecord returnBook(String patronId, String isbn) {
        patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));

        LendingRecord record = lendingRepository.findActiveByPatronAndIsbn(patronId, isbn)
                .orElseThrow(() -> new RuntimeException("No active borrow found for patron: " + patronId + " and ISBN: " + isbn));

        record.setReturnDate(LocalDate.now());

        List<Reservation> pendingReservations = reservationRepository.findPendingByIsbn(isbn);
        if (!pendingReservations.isEmpty()) {
            Reservation next = pendingReservations.get(0);
            book.setStatus(Book.BookStatus.RESERVED);
            next.setStatus(Reservation.ReservationStatus.FULFILLED);
            logger.info("Book returned and reserved for next patron: " + next.getPatronId());
            notifyReservationFulfilled(next.getReservationId(), next.getPatronId(), isbn);
        } else {
            book.setStatus(Book.BookStatus.AVAILABLE);
            notifyBookAvailable(isbn, book.getTitle());
        }

        bookRepository.save(book);
        logger.info("Book returned - ISBN: " + isbn + " by patron: " + patronId);
        notifyBookReturned(isbn, patronId);
        return record;
    }

    public Reservation reserveBook(String patronId, String isbn) {
        patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));

        bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));

        if (reservationRepository.hasPendingReservation(patronId, isbn)) {
            throw new RuntimeException("Patron " + patronId + " already has a reservation for ISBN: " + isbn);
        }

        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(reservationId, patronId, isbn, LocalDate.now());
        reservationRepository.save(reservation);

        Patron patron = patronRepository.findById(patronId).get();
        patron.addReservation(isbn);

        logger.info("Reservation created for patron: " + patronId + " for ISBN: " + isbn);
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found: " + reservationId));
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        logger.info("Reservation cancelled: " + reservationId);
    }

    public List<LendingRecord> getBorrowingHistory(String patronId) {
        patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));
        return lendingRepository.findByPatronId(patronId);
    }

    public List<LendingRecord> getOverdueRecords() {
        return lendingRepository.findOverdue();
    }

    public List<LendingRecord> getActiveLendings() {
        List<LendingRecord> active = new ArrayList<>();
        for (LendingRecord record : lendingRepository.findAll()) {
            if (!record.isReturned()) {
                active.add(record);
            }
        }
        return active;
    }

    public List<Reservation> getReservations(String isbn) {
        return reservationRepository.findPendingByIsbn(isbn);
    }

    public List<Reservation> getPatronReservations(String patronId) {
        return reservationRepository.findByPatronId(patronId);
    }
}
