package com.apps.quantitymeasurement.model;

import java.io.Serializable;
import java.util.Objects;

/** External transfer contract: value, unit name and measurement category. */
public final class QuantityDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private final double value;
    private final String unit;
    private final String measurementType;

    public QuantityDTO(double value, String unit, String measurementType) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Quantity value must be finite");
        this.unit = Objects.requireNonNull(unit, "Unit is required").trim().toUpperCase(java.util.Locale.ROOT);
        this.measurementType = Objects.requireNonNull(measurementType, "Measurement type is required")
                .trim().toUpperCase(java.util.Locale.ROOT);
        if (this.unit.isEmpty() || this.measurementType.isEmpty())
            throw new IllegalArgumentException("Unit and measurement type must not be blank");
        this.value = value;
    }

    public double getValue() { return value; }
    public String getUnit() { return unit; }
    public String getMeasurementType() { return measurementType; }

    @Override public String toString() {
        return "QuantityDTO{value=" + value + ", unit='" + unit +
                "', measurementType='" + measurementType + "'}";
    }
}
