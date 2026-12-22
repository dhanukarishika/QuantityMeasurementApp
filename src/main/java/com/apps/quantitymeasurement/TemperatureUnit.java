package com.apps.quantitymeasurement;

import java.util.function.DoubleUnaryOperator;

/**
 * Temperature scales are affine, unlike length, weight or volume.
 * Celsius is the common base scale. Absolute temperatures support equality
 * and conversion, but not addition, subtraction or division in UC14.
 */
public enum TemperatureUnit implements IMeasurable {
    CELSIUS(value -> value, value -> value),
    FAHRENHEIT(value -> (value - 32.0) * (5.0 / 9.0),
               celsius -> celsius * (9.0 / 5.0) + 32.0),
    KELVIN(value -> value - 273.15,
           celsius -> celsius + 273.15);

    private final DoubleUnaryOperator toCelsius;
    private final DoubleUnaryOperator fromCelsius;
    private final SupportsArithmetic arithmeticSupported = () -> false;

    TemperatureUnit(DoubleUnaryOperator toCelsius, DoubleUnaryOperator fromCelsius) {
        this.toCelsius = toCelsius;
        this.fromCelsius = fromCelsius;
    }

    /**
     * Temperature scales have an offset. A single multiplicative factor does
     * not represent temperature conversion; this metadata is not used.
     */
    @Override
    public double getConversionFactor() {
        return 1.0;
    }

    @Override
    public double convertToBaseUnit(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Temperature must be finite");
        }
        double result = toCelsius.applyAsDouble(value);
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Temperature conversion overflow");
        }
        return result;
    }

    @Override
    public double convertFromBaseUnit(double baseValue) {
        if (!Double.isFinite(baseValue)) {
            throw new IllegalArgumentException("Temperature must be finite");
        }
        double result = fromCelsius.applyAsDouble(baseValue);
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Temperature conversion overflow");
        }
        return result;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    /** Report unsupported arithmetic for absolute temperature values. */
    @Override
    public boolean supportsArithmetic() {
        return arithmeticSupported.isSupported();
    }

    @Override
    public void validateOperationSupport(String operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Operation must not be null");
        }
        throw new UnsupportedOperationException(
                "Temperature does not support " + operation.toLowerCase(java.util.Locale.ROOT)
                        + " on absolute temperature values");
    }
}
