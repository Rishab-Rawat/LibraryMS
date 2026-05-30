package com.library.service;

import com.library.exception.PatronNotFoundException;
import com.library.factory.PatronFactory;
import com.library.logging.LibraryLogger;
import com.library.model.Patron;
import com.library.repository.PatronRepository;

import java.util.List;

public class PatronService {

    private LibraryLogger logger = LibraryLogger.getInstance();
    private PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    public Patron addPatron(String patronId, String name, String email, String phone) {
        Patron patron = PatronFactory.createPatron(patronId, name, email, phone);
        patronRepository.save(patron);
        logger.info("Added patron: " + name + " with ID: " + patronId);
        return patron;
    }

    public Patron addPremiumPatron(String patronId, String name, String email, String phone) {
        Patron patron = PatronFactory.createPatron(PatronFactory.PatronType.PREMIUM, patronId, name, email, phone);
        patronRepository.save(patron);
        logger.info("Added premium patron: " + name + " with ID: " + patronId);
        return patron;
    }

    public Patron getPatron(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));
    }

    public Patron updatePatron(String patronId, String name, String email, String phone) {
        Patron patron = getPatron(patronId);
        patron.setName(name);
        patron.setEmail(email);
        patron.setPhone(phone);
        patronRepository.save(patron);
        logger.info("Updated patron with ID: " + patronId);
        return patron;
    }

    public void removePatron(String patronId) {
        getPatron(patronId);
        patronRepository.remove(patronId);
        logger.info("Removed patron with ID: " + patronId);
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }

    public boolean exists(String patronId) {
        return patronRepository.existsById(patronId);
    }
}
