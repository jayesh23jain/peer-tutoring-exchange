package edu.sst.peertutoringexchange.exception;

/**
 * Raised when a requested tutoring offer ID does not exist.
 */
public class TutoringOfferNotFoundException extends RuntimeException {

    public TutoringOfferNotFoundException(String message) {
        super(message);
    }
}
