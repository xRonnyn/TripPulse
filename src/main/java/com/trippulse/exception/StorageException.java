package com.trippulse.exception;

public class StorageException extends TripPulseException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}