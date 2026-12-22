package com.apps.quantitymeasurement.repository;

import com.apps.quantitymeasurement.util.ApplicationConfig;
import com.apps.quantitymeasurement.util.ConnectionPool;

/** Configurable repository factory; service/controller depend on the interface. */
public final class QuantityMeasurementRepositoryFactory {
    private QuantityMeasurementRepositoryFactory() { }

    public static IQuantityMeasurementRepository create(ApplicationConfig config) {
        if ("cache".equalsIgnoreCase(config.repositoryType())) {
            return QuantityMeasurementCacheRepository.getInstance();
        }
        if ("database".equalsIgnoreCase(config.repositoryType())) {
            ConnectionPool pool = new ConnectionPool(config);
            try {
                return new QuantityMeasurementDatabaseRepository(pool, true);
            } catch (RuntimeException ex) {
                pool.close();
                throw ex;
            }
        }
        throw new IllegalArgumentException("Unknown repository type: " + config.repositoryType());
    }
}
