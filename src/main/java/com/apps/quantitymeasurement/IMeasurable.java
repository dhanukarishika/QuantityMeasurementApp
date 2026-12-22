package com.apps.quantitymeasurement;

/**
 * Contract implemented by units in any compatible measurement category.
 * Conversions are relative to that category's base unit.
 */
public interface IMeasurable {
    double getConversionFactor();
    double convertToBaseUnit(double value);
    double convertFromBaseUnit(double baseValue);
    String getUnitName();

    /**
     * Canonical equality resolution in base units. Default is suitable for length;
     * a category with approximate published factors may choose another resolution.
     */
    default double equalityResolution() {
        return 1e-12;
    }

    /** A capability predicate used by unit categories that limit arithmetic. */
    @FunctionalInterface
    interface SupportsArithmetic {
        boolean isSupported();
    }

    /** Existing categories retain arithmetic support without code changes. */
    default boolean supportsArithmetic() {
        SupportsArithmetic supported = () -> true;
        return supported.isSupported();
    }

    default boolean supportsAddition() {
        return supportsArithmetic();
    }

    default boolean supportsSubtraction() {
        return supportsArithmetic();
    }

    default boolean supportsDivision() {
        return supportsArithmetic();
    }

    /**
     * Allows a unit category to reject particular arithmetic operations.
     * ADD, SUBTRACT and DIVIDE are the operation names used by Quantity.
     */
    default void validateOperationSupport(String operation) {
        boolean supported;
        switch (operation.toUpperCase(java.util.Locale.ROOT)) {
            case "ADD":
            case "ADDITION":
                supported = supportsAddition();
                break;
            case "SUBTRACT":
            case "SUBTRACTION":
                supported = supportsSubtraction();
                break;
            case "DIVIDE":
            case "DIVISION":
                supported = supportsDivision();
                break;
            default:
                throw new IllegalArgumentException("Unknown arithmetic operation: " + operation);
        }
        if (!supported) {
            throw new UnsupportedOperationException(
                    getUnitName() + " does not support " + operation.toLowerCase(java.util.Locale.ROOT));
        }
    }
}
