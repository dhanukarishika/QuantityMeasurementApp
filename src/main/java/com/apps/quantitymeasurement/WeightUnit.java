package com.apps.quantitymeasurement;

/**
 * Standalone weight units expressed as kilograms per unit.
 * Conversion responsibility belongs to the enum, independent of length units.
 */
public enum WeightUnit implements IMeasurable {
    KILOGRAM(1.0),
    GRAM(0.001),
    POUND(0.453592);

    private final double conversionFactor;

    WeightUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public double equalityResolution() {
        return 1e-5;
    }

    /** Returns the number of kilograms in one unit. */
    public double getConversionFactor() {
        return conversionFactor;
    }

    /** Converts a finite value in this unit into kilograms. */
    public double convertToBaseUnit(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Weight value must be finite");
        }
        double converted = value * conversionFactor;
        if (!Double.isFinite(converted)) {
            throw new IllegalArgumentException("Converted weight exceeds double range");
        }
        return converted;
    }

    /** Converts a finite value in kilograms into this unit. */
    public double convertFromBaseUnit(double baseValue) {
        if (!Double.isFinite(baseValue)) {
            throw new IllegalArgumentException("Weight value must be finite");
        }
        double converted = baseValue / conversionFactor;
        if (!Double.isFinite(converted)) {
            throw new IllegalArgumentException("Converted weight exceeds double range");
        }
        return converted;
    }
}
