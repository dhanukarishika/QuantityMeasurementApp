package com.apps.quantitymeasurement;

import java.util.Objects;

/**
 * Immutable length value. Delegates all base-unit conversions to LengthUnit.
 * UC8: the unit enum is standalone, while Length manages comparisons and arithmetic.
 */
public final class Length {
    private final double value;
    private final LengthUnit unit;

    /** Construct a finite measurement with a supported unit. */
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

    /**
     * Convert using the FEET base unit; preserve double precision, without
     * rounding. Nonfinite inputs/outputs and null units are invalid.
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
        // Unit-specific formulas live in LengthUnit, not here.
        return target.convertFromBaseUnit(source.convertToBaseUnit(value));
    }

    /** Convert without changing the original object. */
    public Length convertTo(LengthUnit target) {
        return new Length(convert(value, unit, target), target);
    }

    /** UC6: return a new sum in this (first operand's) unit. */
    public Length add(Length other) {
        return add(this, other, unit);
    }

    /** UC7: return a new sum in the explicitly requested target unit. */
    public Length add(Length other, LengthUnit targetUnit) {
        return add(this, other, targetUnit);
    }

    /**
     * Shared addition logic for all overloads; normalize to feet then convert.
     * @throws IllegalArgumentException for null arguments or non-finite results
     */
    public static Length add(Length first, Length second, LengthUnit targetUnit) {
        if (first == null || second == null || targetUnit == null) {
            throw new IllegalArgumentException("Both lengths and target unit are required");
        }
        double sum = first.unit.convertToBaseUnit(first.value)
                + second.unit.convertToBaseUnit(second.value);
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("Sum exceeds double range");
        }
        return new Length(targetUnit.convertFromBaseUnit(sum), targetUnit);
    }

    /** UC6: defaults to the first length's unit. */
    public static Length add(Length first, Length second) {
        if (first == null) {
            throw new IllegalArgumentException("First length is required");
        }
        return add(first, second, first.unit);
    }

    /** Adds two raw lengths, expressing the sum in targetUnit. */
    public static Length add(double firstValue, LengthUnit firstUnit,
                             double secondValue, LengthUnit secondUnit,
                             LengthUnit targetUnit) {
        return add(new Length(firstValue, firstUnit),
                new Length(secondValue, secondUnit), targetUnit);
    }

    /**
     * Canonical equality key in feet. Normalize representational noise from
     * mixed-unit floating-point conversions, without changing returned values.
     * Signed zero is preserved to retain UC1-UC7 Double.compare semantics.
     */
    private double equalityKey() {
        double feet = unit.convertToBaseUnit(value);
        if (feet == 0.0 || !Double.isFinite(feet) || Math.abs(feet) >= 1e12) {
            return feet;
        }
        return Math.rint(feet * 1e12) / 1e12;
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
        return Double.compare(equalityKey(), other.equalityKey()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(equalityKey());
    }

    @Override
    public String toString() {
        return "Length{value=" + value + ", unit=" + unit + "}";
    }
}
