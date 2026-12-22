package com.apps.quantitymeasurement;

import java.util.Objects;

/**
 * Generic immutable measurement with one implementation of equality, conversion
 * and addition for every compatible category of units.
 *
 * @param <U> unit type, e.g. LengthUnit or WeightUnit
 */
public final class Quantity<U extends IMeasurable> {
    private final double value;
    private final U unit;

    public Quantity(double value, U unit) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Quantity value must be finite");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Quantity unit must not be null");
        }
        this.value = value;
        this.unit = unit;
    }

    public double getValue() {
        return value;
    }

    public U getUnit() {
        return unit;
    }

    private void requireCompatible(IMeasurable otherUnit) {
        if (otherUnit == null || unit.getClass() != otherUnit.getClass()) {
            throw new IllegalArgumentException("Units belong to different measurement categories");
        }
    }

    /**
     * Returns a new instance in the target unit with full double precision.
     * No rounding is applied to actual measurement values.
     */
    public Quantity<U> convertTo(U target) {
        requireCompatible(target);
        if (unit == target) {
            return new Quantity<>(value, target);
        }
        double base = unit.convertToBaseUnit(value);
        return new Quantity<>(target.convertFromBaseUnit(base), target);
    }

    /** Add a compatible quantity, keeping this quantity's unit. */
    public Quantity<U> add(Quantity<U> other) {
        return add(other, unit);
    }

    /** Add a compatible quantity and express the result in the chosen unit. */
    public Quantity<U> add(Quantity<U> other, U target) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity must not be null");
        }
        requireCompatible(other.unit);
        requireCompatible(target);
        double sum = unit.convertToBaseUnit(value) +
                other.unit.convertToBaseUnit(other.value);
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("Sum exceeds double range");
        }
        return new Quantity<>(target.convertFromBaseUnit(sum), target);
    }

    /**
     * Returns the difference in this quantity's unit. Subtraction is not
     * commutative; the result does not mutate either operand.
     *
     * @param other quantity to subtract, of the same measurement category
     * @return new quantity rounded to two decimal places
     * @throws IllegalArgumentException for null or incompatible operands
     */
    public Quantity<U> subtract(Quantity<U> other) {
        return subtract(other, unit);
    }

    /**
     * Subtracts a compatible quantity and expresses the result in target.
     *
     * @param other quantity to subtract
     * @param target non-null target unit of the same category
     * @return new quantity, rounded to two decimal places using Math.round
     * @throws IllegalArgumentException for null, incompatible, or overflowing inputs
     */
    public Quantity<U> subtract(Quantity<U> other, U target) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity must not be null");
        }
        requireCompatible(other.unit);
        requireCompatible(target);
        double difference = unit.convertToBaseUnit(value)
                - other.unit.convertToBaseUnit(other.value);
        if (!Double.isFinite(difference)) {
            throw new IllegalArgumentException("Difference exceeds double range");
        }
        double converted = target.convertFromBaseUnit(difference);
        // Preserve large finite magnitudes rather than overflowing scaled rounding.
        if (Math.abs(converted) > 1e14) {
            return new Quantity<>(converted, target);
        }
        double rounded = Math.round(converted * 100.0) / 100.0;
        return new Quantity<>(rounded, target);
    }

    /**
     * Divides this measurement by another measurement of the same category.
     * Units cancel and the answer is a dimensionless double, not a Quantity.
     *
     * @param other non-null divisor of the same category
     * @return finite dimensionless ratio without rounding
     * @throws ArithmeticException when dividing by zero or producing nonfinite ratio
     * @throws IllegalArgumentException for null or incompatible quantities
     */
    public double divide(Quantity<U> other) {
        if (other == null) {
            throw new IllegalArgumentException("Divisor must not be null");
        }
        requireCompatible(other.unit);
        if (other.value == 0.0) {
            throw new ArithmeticException("Cannot divide by zero quantity");
        }
        double numerator = unit.convertToBaseUnit(value);
        double denominator = other.unit.convertToBaseUnit(other.value);
        if (denominator == 0.0) {
            throw new ArithmeticException("Cannot divide by zero quantity");
        }
        double result = numerator / denominator;
        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Division result exceeds double range");
        }
        return result;
    }

    /**
     * Equal quantities have the same canonical quantized base-unit key.
     * This makes equals transitive and hashCode consistent even when some
     * published cross-unit factors are approximate.
     */
    private double equalityKey() {
        double base = unit.convertToBaseUnit(value);
        double resolution = unit.equalityResolution();
        if (base == 0.0 || !Double.isFinite(base) ||
                Math.abs(base) >= 1e12 || Math.abs(base / resolution) >= 1e15) {
            return base;
        }
        return Math.rint(base / resolution) * resolution;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Quantity<?>)) {
            return false;
        }
        Quantity<?> other = (Quantity<?>) obj;
        return unit.getClass() == other.unit.getClass() &&
                Double.compare(equalityKey(), other.equalityKey()) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(unit.getClass(), Double.hashCode(equalityKey()));
    }

    @Override
    public String toString() {
        return "Quantity{value=" + value + ", unit=" + unit.getUnitName() + "}";
    }
}
