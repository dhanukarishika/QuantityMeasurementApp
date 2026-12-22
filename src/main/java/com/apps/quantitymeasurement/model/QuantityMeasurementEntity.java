package com.apps.quantitymeasurement.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable serializable audit record for a measurement operation. */
public final class QuantityMeasurementEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String operation;
    private final QuantityDTO firstOperand;
    private final QuantityDTO secondOperand;
    private final QuantityDTO resultQuantity;
    private final Double scalarResult;
    private final Boolean equalityResult;
    private final String error;
    private final Instant createdAt;

    private QuantityMeasurementEntity(String operation, QuantityDTO first, QuantityDTO second,
                                      QuantityDTO result, Double scalar, Boolean equality, String error) {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Instant.now();
        this.operation = Objects.requireNonNull(operation, "Operation required");
        this.firstOperand = first;
        this.secondOperand = second;
        this.resultQuantity = result;
        this.scalarResult = scalar;
        this.equalityResult = equality;
        this.error = error;
    }

    public static QuantityMeasurementEntity converted(String operation, QuantityDTO input, QuantityDTO result) {
        return new QuantityMeasurementEntity(operation, input, null, result, null, null, null);
    }
    public static QuantityMeasurementEntity arithmetic(String operation, QuantityDTO left,
                                                        QuantityDTO right, QuantityDTO result) {
        return new QuantityMeasurementEntity(operation, left, right, result, null, null, null);
    }
    public static QuantityMeasurementEntity scalar(String operation, QuantityDTO left,
                                                    QuantityDTO right, double result) {
        return new QuantityMeasurementEntity(operation, left, right, null, result, null, null);
    }
    public static QuantityMeasurementEntity comparison(QuantityDTO left, QuantityDTO right, boolean equal) {
        return new QuantityMeasurementEntity("COMPARE", left, right, null, null, equal, null);
    }
    public static QuantityMeasurementEntity failure(String operation, QuantityDTO left,
                                                     QuantityDTO right, String error) {
        return new QuantityMeasurementEntity(operation, left, right, null, null, null,
                Objects.requireNonNull(error, "Error message required"));
    }
    public String getId() { return id; }
    public String getOperation() { return operation; }
    public QuantityDTO getFirstOperand() { return firstOperand; }
    public QuantityDTO getSecondOperand() { return secondOperand; }
    public QuantityDTO getResultQuantity() { return resultQuantity; }
    public Double getScalarResult() { return scalarResult; }
    public Boolean getEqualityResult() { return equalityResult; }
    public String getError() { return error; }
    public boolean hasError() { return error != null; }
    public Instant getCreatedAt() { return createdAt; }
    @Override public String toString() {
        return "QuantityMeasurementEntity{operation=" + operation +
                ", result=" + (resultQuantity != null ? resultQuantity :
                scalarResult != null ? scalarResult : equalityResult) +
                (hasError() ? ", error=" + error : "") + "}";
    }
}
