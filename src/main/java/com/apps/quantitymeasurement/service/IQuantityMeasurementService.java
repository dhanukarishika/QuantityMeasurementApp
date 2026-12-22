package com.apps.quantitymeasurement.service;

import com.apps.quantitymeasurement.model.QuantityDTO;
import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;

/** Business service contract independent of console, HTTP and persistence details. */
public interface IQuantityMeasurementService {
    QuantityMeasurementEntity compare(QuantityDTO first, QuantityDTO second);
    QuantityMeasurementEntity convert(QuantityDTO input, String targetUnit);
    QuantityMeasurementEntity add(QuantityDTO first, QuantityDTO second, String targetUnit);
    QuantityMeasurementEntity subtract(QuantityDTO first, QuantityDTO second, String targetUnit);
    QuantityMeasurementEntity divide(QuantityDTO first, QuantityDTO second);
}
