package com.apps.quantitymeasurement.repository;

import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import java.util.List;
import java.util.Optional;

/** Persistence boundary for quantity operation history. */
public interface IQuantityMeasurementRepository {
    QuantityMeasurementEntity save(QuantityMeasurementEntity entity);
    List<QuantityMeasurementEntity> getAllMeasurements();
    Optional<QuantityMeasurementEntity> findById(String id);
}
