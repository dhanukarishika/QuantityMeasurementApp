package com.apps.quantitymeasurement;

/**
 * Length units with conversion responsibility delegated to this standalone enum.
 * The shared base unit is FEET. The centimeter factor retains the UC4
 * assignment approximation (1 cm = 0.393701 inches).
 */
public enum LengthUnit implements IMeasurable {
    FEET(1.0),
    INCHES(1.0 / 12.0),
    YARDS(3.0),
    CENTIMETERS(0.393701 / 12.0);

    private final double conversionFactor;

    LengthUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    /** @return the number of feet in one unit of this enum constant */
    public double getConversionFactor() {
        return conversionFactor;
    }

    /** Convert a finite measurement in this unit to feet. */
    public double convertToBaseUnit(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Length value must be finite");
        }
        double result = value * conversionFactor;
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Converted length exceeds double range");
        }
        return result;
    }

    /** Convert a finite measurement in feet to this unit. */
    public double convertFromBaseUnit(double baseValue) {
        if (!Double.isFinite(baseValue)) {
            throw new IllegalArgumentException("Length value must be finite");
        }
        double result = baseValue / conversionFactor;
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Converted length exceeds double range");
        }
        return result;
    }
}
