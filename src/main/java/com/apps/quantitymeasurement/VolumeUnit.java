package com.apps.quantitymeasurement;

/**
 * Volume units, with litre as the base unit.
 * Gallon represents a US liquid gallon using the UC11 approximate factor.
 */
public enum VolumeUnit implements IMeasurable {
    LITRE(1.0),
    MILLILITRE(0.001),
    GALLON(3.78541);

    private final double conversionFactor;

    VolumeUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public double getConversionFactor() {
        return conversionFactor;
    }

    @Override
    public double convertToBaseUnit(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Volume value must be finite");
        }
        double base = value * conversionFactor;
        if (!Double.isFinite(base)) {
            throw new IllegalArgumentException("Converted volume exceeds double range");
        }
        return base;
    }

    @Override
    public double convertFromBaseUnit(double baseValue) {
        if (!Double.isFinite(baseValue)) {
            throw new IllegalArgumentException("Base volume must be finite");
        }
        double converted = baseValue / conversionFactor;
        if (!Double.isFinite(converted)) {
            throw new IllegalArgumentException("Converted volume exceeds double range");
        }
        return converted;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    /**
     * Quantized equality is required for the UC11 examples using rounded
     * 0.264172 gallons per litre. It is shared by every VolumeUnit constant,
     * keeping equality symmetric, transitive, and hashCode-consistent.
     */
    @Override
    public double equalityResolution() {
        return 1e-5;
    }
}
