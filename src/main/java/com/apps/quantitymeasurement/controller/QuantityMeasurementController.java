package com.apps.quantitymeasurement.controller;

import com.apps.quantitymeasurement.model.QuantityDTO;
import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.service.IQuantityMeasurementService;
import java.util.Objects;

/** Thin transport-independent controller (no HTTP framework required in UC15). */
public final class QuantityMeasurementController {
    private final IQuantityMeasurementService service;

    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = Objects.requireNonNull(service, "Service required");
    }
    public QuantityMeasurementEntity performComparison(QuantityDTO first, QuantityDTO second) {
        return service.compare(first, second);
    }
    public QuantityMeasurementEntity performConversion(QuantityDTO input, String targetUnit) {
        return service.convert(input, targetUnit);
    }
    public QuantityMeasurementEntity performAddition(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return service.add(first, second, targetUnit);
    }
    public QuantityMeasurementEntity performAddition(QuantityDTO first, QuantityDTO second) {
        return performAddition(first, second, null);
    }
    public QuantityMeasurementEntity performSubtraction(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return service.subtract(first, second, targetUnit);
    }
    public QuantityMeasurementEntity performSubtraction(QuantityDTO first, QuantityDTO second) {
        return performSubtraction(first, second, null);
    }
    public QuantityMeasurementEntity performDivision(QuantityDTO first, QuantityDTO second) {
        return service.divide(first, second);
    }
}
