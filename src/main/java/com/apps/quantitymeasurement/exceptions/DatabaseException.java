package com.apps.quantitymeasurement.exceptions;

/** Wraps database failures without leaking SQL details into service APIs. */
public class DatabaseException extends QuantityMeasurementException {
    public DatabaseException(String message) { super(message); }
    public DatabaseException(String message, Throwable cause) { super(message, cause); }
}
