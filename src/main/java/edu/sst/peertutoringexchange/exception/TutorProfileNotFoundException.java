package edu.sst.peertutoringexchange.exception;

/**
 * Raised when a requested tutor profile or owner ID does not exist.
 */
public class TutorProfileNotFoundException extends RuntimeException {

    public TutorProfileNotFoundException(String message) {
        super(message);
    }
}
