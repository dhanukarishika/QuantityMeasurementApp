package com.apps.quantitymeasurement.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuantityMeasurementJpaRepository extends JpaRepository<QuantityMeasurementJpaEntity, String> {
    List<QuantityMeasurementJpaEntity> findByOperationIgnoreCaseOrderByCreatedAtAsc(String operation);
    List<QuantityMeasurementJpaEntity> findByMeasurementTypeIgnoreCaseOrderByCreatedAtAsc(String type);
    List<QuantityMeasurementJpaEntity> findByErrorTrueOrderByCreatedAtAsc();
    long countByOperationIgnoreCase(String operation);
    List<QuantityMeasurementJpaEntity> findAllByOrderByCreatedAtAsc();
}
