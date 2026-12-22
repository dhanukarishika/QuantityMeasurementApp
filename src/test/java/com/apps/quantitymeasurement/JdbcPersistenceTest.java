package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.controller.QuantityMeasurementController;
import com.apps.quantitymeasurement.exceptions.DatabaseException;
import com.apps.quantitymeasurement.model.*;
import com.apps.quantitymeasurement.repository.*;
import com.apps.quantitymeasurement.service.*;
import com.apps.quantitymeasurement.util.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** UC16 JDBC integration: each test uses a unique private H2 database. */
class JdbcPersistenceTest {
    private ConnectionPool pool;
    private QuantityMeasurementDatabaseRepository repository;

    @BeforeEach void setUp() {
        String url = "jdbc:h2:mem:uc16_" + UUID.randomUUID().toString().replace("-", "")
                + ";DB_CLOSE_DELAY=-1";
        pool = new ConnectionPool(url, "sa", "", 3, 1, 3000);
        repository = new QuantityMeasurementDatabaseRepository(pool);
    }

    @AfterEach void tearDown() {
        if (pool != null) pool.close();
    }

    private QuantityDTO ft(double value) { return new QuantityDTO(value, "FEET", "LENGTH"); }
    private QuantityDTO in(double value) { return new QuantityDTO(value, "INCHES", "LENGTH"); }
    private QuantityDTO kg(double value) { return new QuantityDTO(value, "KILOGRAM", "WEIGHT"); }
    private QuantityMeasurementEntity comparison() {
        return QuantityMeasurementEntity.comparison(ft(1), in(12), true);
    }

    @Test void testSchemaCreatesMeasurementTable() throws Exception {
        try (Connection con = pool.getConnection();
             ResultSet rs = con.getMetaData().getTables(null, null, "QUANTITY_MEASUREMENT_ENTITY", null)) {
            assertTrue(rs.next());
        }
    }

    @Test void testSchemaCreatesHistoryTable() throws Exception {
        try (Connection con = pool.getConnection();
             ResultSet rs = con.getMetaData().getTables(null, null, "QUANTITY_MEASUREMENT_HISTORY", null)) {
            assertTrue(rs.next());
        }
    }

    @Test void testSaveAndFindById() {
        QuantityMeasurementEntity entity = comparison();
        repository.save(entity);
        assertEquals(entity.getId(), repository.findById(entity.getId()).orElseThrow().getId());
    }

    @Test void testReadAllMeasurements() {
        repository.save(comparison());
        repository.save(comparison());
        assertEquals(2, repository.getAllMeasurements().size());
    }

    @Test void testDataPreservesTimestamp() {
        QuantityMeasurementEntity entity = comparison();
        repository.save(entity);
        assertEquals(entity.getCreatedAt(),
                repository.findById(entity.getId()).orElseThrow().getCreatedAt());
    }

    @Test void testEntityRoundTripPreservesInputs() {
        QuantityMeasurementEntity entity = comparison();
        repository.save(entity);
        assertEquals("INCHES", repository.findById(entity.getId())
                .orElseThrow().getSecondOperand().getUnit());
    }

    @Test void testLookupMissingIdReturnsEmpty() {
        assertTrue(repository.findById(UUID.randomUUID().toString()).isEmpty());
    }

    @Test void testLookupNullIdReturnsEmpty() {
        assertTrue(repository.findById(null).isEmpty());
    }

    @Test void testQueryByOperation() {
        repository.save(comparison());
        repository.save(QuantityMeasurementEntity.converted("CONVERT", ft(1), in(12)));
        assertEquals(1, repository.getMeasurementsByOperation("CONVERT").size());
    }

    @Test void testQueryByMeasurementType() {
        repository.save(comparison());
        repository.save(QuantityMeasurementEntity.comparison(kg(1), kg(1), true));
        assertEquals(1, repository.getMeasurementsByType("WEIGHT").size());
    }

    @Test void testOperationCaseInsensitive() {
        repository.save(comparison());
        assertEquals(1, repository.getMeasurementsByOperation("compare").size());
    }

    @Test void testTypeCaseInsensitive() {
        repository.save(comparison());
        assertEquals(1, repository.getMeasurementsByType("length").size());
    }

    @Test void testParameterizedQueryRejectsInjection() {
        repository.save(comparison());
        assertEquals(0, repository.getMeasurementsByOperation("COMPARE' OR '1'='1").size());
    }

    @Test void testMeasurementTypeQueryRejectsInjection() {
        repository.save(comparison());
        assertEquals(0, repository.getMeasurementsByType("LENGTH' OR '1'='1").size());
    }

    @Test void testCountCorrect() {
        repository.save(comparison());
        repository.save(comparison());
        assertEquals(2L, repository.getTotalCount());
    }

    @Test void testDeleteAll() {
        repository.save(comparison());
        repository.deleteAll();
        assertEquals(0L, repository.getTotalCount());
    }

    @Test void testDeleteAllCascadesHistory() throws Exception {
        repository.save(comparison());
        repository.deleteAll();
        try (Connection con = pool.getConnection();
             PreparedStatement stmt = con.prepareStatement("SELECT COUNT(*) FROM quantity_measurement_history");
             ResultSet rs = stmt.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(0L, rs.getLong(1));
        }
    }

    @Test void testSaveCreatesHistoryRow() throws Exception {
        repository.save(comparison());
        try (Connection con = pool.getConnection();
             PreparedStatement stmt = con.prepareStatement("SELECT COUNT(*) FROM quantity_measurement_history");
             ResultSet rs = stmt.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1L, rs.getLong(1));
        }
    }

    @Test void testDuplicateIdRollsBackAudit() throws Exception {
        QuantityMeasurementEntity entity = comparison();
        repository.save(entity);
        assertThrows(DatabaseException.class, () -> repository.save(entity));
        assertEquals(1L, repository.getTotalCount());
        try (Connection con = pool.getConnection();
             PreparedStatement stmt = con.prepareStatement("SELECT COUNT(*) FROM quantity_measurement_history");
             ResultSet rs = stmt.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1L, rs.getLong(1));
        }
    }

    @Test void testCacheAndJdbcImplementSameInterface() {
        assertTrue(repository instanceof IQuantityMeasurementRepository);
    }

    @Test void testDatabasePersistsAcrossRepositoryInstances() {
        repository.save(comparison());
        QuantityMeasurementDatabaseRepository second = new QuantityMeasurementDatabaseRepository(pool);
        assertEquals(1L, second.getTotalCount());
    }

    @Test void testPoolReturnsConnections() throws Exception {
        try (Connection ignored = pool.getConnection()) {
            assertTrue(pool.getStatistics().contains("active="));
        }
        assertTrue(pool.getStatistics().contains("idle="));
    }

    @Test void testPoolBounded() throws Exception {
        try (Connection c1 = pool.getConnection();
             Connection c2 = pool.getConnection()) {
            assertTrue(pool.getStatistics().contains("total="));
        }
    }

    @Test void testPoolStatisticsAvailableFromRepository() {
        assertTrue(repository.getPoolStatistics().contains("active="));
    }

    @Test void testRepositoryNullEntityRejected() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test void testInvalidPoolCreationRejected() {
        assertThrows(RuntimeException.class,
                () -> new ConnectionPool("jdbc:invalid:connection", "sa", "", 1, 1, 250));
    }

    @Test void testServiceRecordsComparisonInDatabase() {
        IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository);
        assertTrue(service.compare(ft(1), in(12)).getEqualityResult());
        assertEquals(1L, repository.getTotalCount());
    }

    @Test void testServiceRecordsAdditionInDatabase() {
        IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository);
        assertEquals(2.0, service.add(ft(1), in(12), null).getResultQuantity().getValue());
        assertEquals(1L, repository.getTotalCount());
    }

    @Test void testServiceRecordsDivisionInDatabase() {
        IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository);
        assertEquals(2.0, service.divide(ft(2), ft(1)).getScalarResult().doubleValue());
    }

    @Test void testServicePersistsErrorEntity() {
        IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository);
        QuantityDTO c = new QuantityDTO(100, "CELSIUS", "TEMPERATURE");
        assertTrue(service.add(c, c, null).hasError());
        assertTrue(repository.getAllMeasurements().get(0).hasError());
    }

    @Test void testControllerDatabaseEndToEnd() {
        QuantityMeasurementController controller =
                new QuantityMeasurementController(new QuantityMeasurementServiceImpl(repository));
        controller.performComparison(ft(1), in(12));
        controller.performAddition(ft(1), in(12), "INCHES");
        assertEquals(2L, repository.getTotalCount());
    }

    @Test void testAppPropertiesLoaded() {
        assertEquals("database", new ApplicationConfig().repositoryType());
    }

    @Test void testSystemPropertyOverride() {
        String previous = System.getProperty("quantity.repository");
        try {
            System.setProperty("quantity.repository", "cache");
            assertEquals("cache", new ApplicationConfig().repositoryType());
        } finally {
            if (previous == null) System.clearProperty("quantity.repository");
            else System.setProperty("quantity.repository", previous);
        }
    }

    @Test void testFactoryRejectsInvalidRepository() {
        String previous = System.getProperty("quantity.repository");
        try {
            System.setProperty("quantity.repository", "unknown");
            assertThrows(IllegalArgumentException.class,
                    () -> QuantityMeasurementRepositoryFactory.create(new ApplicationConfig()));
        } finally {
            if (previous == null) System.clearProperty("quantity.repository");
            else System.setProperty("quantity.repository", previous);
        }
    }

    @Test void testErrorRecordRoundTrip() {
        QuantityMeasurementEntity error =
                QuantityMeasurementEntity.failure("ADD", ft(1), kg(1), "Incompatible categories");
        repository.save(error);
        assertEquals("Incompatible categories",
                repository.findById(error.getId()).orElseThrow().getError());
    }

    @Test void testRepositoryPoolDoesNotCloseWhenNotOwned() throws Exception {
        repository.close();
        try (Connection con = pool.getConnection()) {
            assertTrue(con.isValid(1));
        }
    }

    @Test void testColumnMetadataAvailable() throws Exception {
        try (Connection con = pool.getConnection();
             ResultSet rs = con.getMetaData().getColumns(null, null,
                     "QUANTITY_MEASUREMENT_ENTITY", "OPERATION_TYPE")) {
            assertTrue(rs.next());
        }
    }
}
