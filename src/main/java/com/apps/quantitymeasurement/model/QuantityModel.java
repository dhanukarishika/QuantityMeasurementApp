package com.apps.quantitymeasurement.model;

import com.apps.quantitymeasurement.IMeasurable;
import com.apps.quantitymeasurement.Quantity;
import java.util.Objects;

/** Type-safe internal service model, separate from the transport DTO. */
public final class QuantityModel<U extends IMeasurable> {
    private final double value;
    private final U unit;

    public QuantityModel(double value, U unit) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Quantity value must be finite");
        this.unit = Objects.requireNonNull(unit, "Unit is required");
        this.value = value;
    }

    public double getValue() { return value; }
    public U getUnit() { return unit; }
    public Quantity<U> toQuantity() { return new Quantity<>(value, unit); }
}
