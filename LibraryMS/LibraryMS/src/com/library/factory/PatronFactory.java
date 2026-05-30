package com.library.factory;

import com.library.model.Patron;
import com.library.model.PremiumPatron;
import com.library.model.RegularPatron;

public class PatronFactory {

    public enum PatronType {
        REGULAR,
        PREMIUM
    }

    public static Patron createPatron(PatronType type, String patronId, String name, String email, String phone) {
        if (type == PatronType.PREMIUM) {
            return new PremiumPatron(patronId, name, email, phone);
        }
        return new RegularPatron(patronId, name, email, phone);
    }

    public static Patron createPatron(String patronId, String name, String email, String phone) {
        return new RegularPatron(patronId, name, email, phone);
    }
}
