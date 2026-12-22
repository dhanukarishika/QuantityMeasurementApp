package com.apps.quantitymeasurement;

import java.util.Objects;

/** Compatibility facade retaining UC9's public Weight API. */
public final class Weight {
    private final Quantity<WeightUnit> quantity;

    public Weight(double value, WeightUnit unit) {
        this.quantity = new Quantity<>(value, Objects.requireNonNull(unit, "Weight unit must not be null"));
    }

    private Weight(Quantity<WeightUnit> quantity) {
        this.quantity = quantity;
    }

    public double getValue() {
        return quantity.getValue();
    }

    public WeightUnit getUnit() {
        return quantity.getUnit();
    }

    public Weight convertTo(WeightUnit target) {
        return new Weight(quantity.convertTo(target));
    }

    public Weight add(Weight other) {
        return add(this, other);
    }

    public Weight add(Weight other, WeightUnit target) {
        return add(this, other, target);
    }

    public static Weight add(Weight first, Weight second) {
        if (first == null) {
            throw new IllegalArgumentException("First weight must not be null");
        }
        return add(first, second, first.getUnit());
    }

    public static Weight add(Weight first, Weight second, WeightUnit target) {
        if (first == null || second == null || target == null) {
            throw new IllegalArgumentException("Weights and target unit must not be null");
        }
        return new Weight(first.quantity.add(second.quantity, target));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Weight)) return false;
        return quantity.equals(((Weight) obj).quantity);
    }

    @Override
    public int hashCode() {
        return quantity.hashCode();
    }

    @Override
    public String toString() {
        return "Weight{value=" + getValue() + ", unit=" + getUnit() + "}";
    }
}
