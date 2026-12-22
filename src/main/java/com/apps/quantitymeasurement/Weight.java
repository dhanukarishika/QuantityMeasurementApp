package com.apps.quantitymeasurement;

import java.util.Objects;

/**
 * Immutable weight measurement. Supports only weight units, never length units.
 * Conversion logic is delegated to the standalone WeightUnit enum.
 */
public final class Weight {
    private final double value;
    private final WeightUnit unit;

    /** Creates a finite weight with a non-null supported unit. */
    public Weight(double value, WeightUnit unit) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Weight value must be finite");
        }
        this.unit = Objects.requireNonNull(unit, "Weight unit must not be null");
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public WeightUnit getUnit() {
        return unit;
    }

    /** Returns a new weight in the requested unit; leaves the source unchanged. */
    public Weight convertTo(WeightUnit target) {
        if (target == null) {
            throw new IllegalArgumentException("Target weight unit must not be null");
        }
        if (unit == target) {
            return new Weight(value, target);
        }
        return new Weight(target.convertFromBaseUnit(unit.convertToBaseUnit(value)), target);
    }

    /** Adds another weight, returning the sum in this object's unit. */
    public Weight add(Weight other) {
        return add(this, other, unit);
    }

    /** Adds another weight, returning the sum in an explicit target unit. */
    public Weight add(Weight other, WeightUnit target) {
        return add(this, other, target);
    }

    /** Adds two weights and returns the result in the first operand's unit. */
    public static Weight add(Weight first, Weight second) {
        if (first == null) {
            throw new IllegalArgumentException("First weight must not be null");
        }
        return add(first, second, first.unit);
    }

    /**
     * Adds two weights using kilograms as the base and returns the chosen unit.
     * Both operands remain unchanged.
     */
    public static Weight add(Weight first, Weight second, WeightUnit target) {
        if (first == null || second == null || target == null) {
            throw new IllegalArgumentException("Weights and target unit must not be null");
        }
        double kilograms = first.unit.convertToBaseUnit(first.value)
                + second.unit.convertToBaseUnit(second.value);
        if (!Double.isFinite(kilograms)) {
            throw new IllegalArgumentException("Sum exceeds double range");
        }
        return new Weight(target.convertFromBaseUnit(kilograms), target);
    }

    /**
     * Canonical value in kilograms, rounded to 1e-5 kg to accommodate the
     * assignment's approximate 2.20462-pound equivalence. This is a quantized
     * equality policy rather than an epsilon-based equals() comparison, so it
     * remains transitive and produces a consistent hashCode.
     */
    private double equalityKey() {
        double kilograms = unit.convertToBaseUnit(value);
        if (kilograms == 0.0 || Math.abs(kilograms) >= 1e12) {
            return kilograms;
        }
        return Math.rint(kilograms * 1e5) / 1e5;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Weight other = (Weight) obj;
        return Double.compare(equalityKey(), other.equalityKey()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(equalityKey());
    }

    @Override
    public String toString() {
        return "Weight{value=" + value + ", unit=" + unit + "}";
    }
}
