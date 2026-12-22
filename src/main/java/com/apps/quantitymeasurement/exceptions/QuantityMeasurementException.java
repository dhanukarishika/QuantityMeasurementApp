package com.apps.quantitymeasurement.exceptions;

/** Consistent application-level failure for quantity operations. */
public class QuantityMeasurementException extends RuntimeException {
    public QuantityMeasurementException(String message) { super(message); }
    public QuantityMeasurementException(String message, Throwable cause) { super(message, cause); }
}
