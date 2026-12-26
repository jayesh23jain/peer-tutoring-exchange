package edu.sst.peertutoringexchange.exception;

/**
 * Raised when a contact email already belongs to another tutor profile.
 */
public class DuplicateTutorProfileEmailException extends RuntimeException {

    public DuplicateTutorProfileEmailException(String message) {
        super(message);
    }
}
