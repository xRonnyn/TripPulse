package com.trippulse.exception;

public class TripPulseException extends Exception {

    public TripPulseException(String message) {
        super(message);
    }

    public TripPulseException(String message, Throwable cause) {
        super(message, cause);
    }
}
