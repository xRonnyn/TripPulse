package com.trippulse.exception;

public class DataSourceException extends TripPulseException {

    public DataSourceException(String message) {
        super(message);
    }

    public DataSourceException(String message, Throwable cause) {
        super(message, cause);
    }
}