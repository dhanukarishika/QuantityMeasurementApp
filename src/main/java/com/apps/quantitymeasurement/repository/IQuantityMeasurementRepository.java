package com.apps.quantitymeasurement.repository;

import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Storage abstraction; defaults preserve UC15's cache implementation. */
public interface IQuantityMeasurementRepository extends AutoCloseable {
    QuantityMeasurementEntity save(QuantityMeasurementEntity entity);
    List<QuantityMeasurementEntity> getAllMeasurements();
    Optional<QuantityMeasurementEntity> findById(String id);

    default List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        return getAllMeasurements().stream()
                .filter(e -> e.getOperation().equalsIgnoreCase(operation))
                .collect(Collectors.toList());
    }

    default List<QuantityMeasurementEntity> getMeasurementsByType(String type) {
        return getAllMeasurements().stream()
                .filter(e -> e.getFirstOperand() != null &&
                        e.getFirstOperand().getMeasurementType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    default long getTotalCount() { return getAllMeasurements().size(); }

    /** Implementations may support cleanup; JDBC and cache override. */
    default void deleteAll() { throw new UnsupportedOperationException("deleteAll not supported"); }
    default String getPoolStatistics() { return "No JDBC connection pool"; }
    default void releaseResources() { }
    @Override default void close() { releaseResources(); }
}
