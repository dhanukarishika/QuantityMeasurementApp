package com.apps.quantitymeasurement;

import java.util.Objects;

/**
 * Compatibility facade for UC1-UC8. Shared algorithms now live in Quantity.
 */
public final class Length {
    private final Quantity<LengthUnit> quantity;

    public Length(double value, LengthUnit unit) {
        this.quantity = new Quantity<>(value, Objects.requireNonNull(unit, "Length unit must not be null"));
    }

    private Length(Quantity<LengthUnit> quantity) {
        this.quantity = quantity;
    }

    public double getValue() {
        return quantity.getValue();
    }

    public LengthUnit getUnit() {
        return quantity.getUnit();
    }

    /** Existing UC5 static conversion API remains available. */
    public static double convert(double value, LengthUnit source, LengthUnit target) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Length value must be finite");
        }
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target units must not be null");
        }
        return new Quantity<>(value, source).convertTo(target).getValue();
    }

    public Length convertTo(LengthUnit target) {
        return new Length(quantity.convertTo(target));
    }

    public Length add(Length other) {
        return add(this, other);
    }

    public Length add(Length other, LengthUnit target) {
        return add(this, other, target);
    }

    public static Length add(Length first, Length second) {
        if (first == null) {
            throw new IllegalArgumentException("First length is required");
        }
        return add(first, second, first.getUnit());
    }

    public static Length add(Length first, Length second, LengthUnit target) {
        if (first == null || second == null || target == null) {
            throw new IllegalArgumentException("Both lengths and target unit are required");
        }
        return new Length(first.quantity.add(second.quantity, target));
    }

    public static Length add(double firstValue, LengthUnit firstUnit,
                             double secondValue, LengthUnit secondUnit, LengthUnit target) {
        return add(new Length(firstValue, firstUnit), new Length(secondValue, secondUnit), target);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Length)) return false;
        return quantity.equals(((Length) obj).quantity);
    }

    @Override
    public int hashCode() {
        return quantity.hashCode();
    }

    @Override
    public String toString() {
        return "Length{value=" + getValue() + ", unit=" + getUnit() + "}";
    }
}
