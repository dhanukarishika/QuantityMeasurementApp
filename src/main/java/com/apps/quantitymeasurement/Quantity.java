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
