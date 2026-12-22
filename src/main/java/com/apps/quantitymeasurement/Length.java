package com.apps.quantitymeasurement;

import java.util.Objects;

/**
 * Immutable length value supporting equality and unit conversion.
 * Conversion factors use inches as the common base unit (UC3-UC5).
 */
public final class Length {

    /** Conversion factors representing the number of inches in one unit. */
    public enum LengthUnit {
        FEET(12.0),
        INCHES(1.0),
        YARDS(36.0),
        CENTIMETERS(0.393701);

        private final double conversionFactor;

        LengthUnit(double conversionFactor) {
            this.conversionFactor = conversionFactor;
        }

        public double getConversionFactor() {
            return conversionFactor;
        }
    }

    private final double value;
    private final LengthUnit unit;

    /**
     * Creates an immutable length measurement.
     *
     * @param value finite numeric length, including zero and negative values
     * @param unit supported length unit
     * @throws IllegalArgumentException if value is NaN or infinite
     * @throws NullPointerException if unit is null (UC3/UC4 behavior)
     */
    public Length(double value, LengthUnit unit) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Length value must be finite and numeric");
        }
        this.unit = Objects.requireNonNull(unit, "Length unit must not be null");
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public LengthUnit getUnit() {
        return unit;
    }

    private double toBaseUnit() {
        return value * unit.getConversionFactor();
    }

    /**
     * Convert a finite length between supported units without rounding.
     *
     * <p>Each factor measures inches per unit. Conversion uses
     * value * (source factor / target factor). The result is subject to normal
     * double floating-point rounding; callers can use an epsilon for assertions.
     *
     * @param value finite source length
     * @param source source unit (non-null)
     * @param target target unit (non-null)
     * @return numeric length expressed in target units
     * @throws IllegalArgumentException for null units, non-finite inputs, or
     *         conversion overflow to a non-finite result
     */
    public static double convert(double value, LengthUnit source, LengthUnit target) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Length value must be finite");
        }
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target units must not be null");
        }
        if (source == target) {
            return value;
        }

        // Compute the ratio first to avoid avoidable intermediate overflow.
        double converted = value * (source.getConversionFactor() / target.getConversionFactor());
        if (!Double.isFinite(converted)) {
            throw new IllegalArgumentException("Converted length exceeds double range");
        }
        return converted;
    }

    /**
     * Converts this measurement to another unit without changing the original.
     *
     * @param target target unit
     * @return a new immutable Length with its value expressed in target units
     * @throws IllegalArgumentException if target is null or conversion overflows
     */
    public Length convertTo(LengthUnit target) {
        return new Length(convert(value, unit, target), target);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Length)) {
            return false;
        }
        Length other = (Length) obj;
        return Double.compare(toBaseUnit(), other.toBaseUnit()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(toBaseUnit());
    }

    @Override
    public String toString() {
        return "Length{value=" + value + ", unit=" + unit + "}";
    }
}
