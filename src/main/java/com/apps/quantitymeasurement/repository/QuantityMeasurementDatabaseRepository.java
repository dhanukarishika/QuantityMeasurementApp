package com.apps.quantitymeasurement.repository;

import com.apps.quantitymeasurement.exceptions.DatabaseException;
import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.util.ConnectionPool;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * JDBC repository with prepared statements, atomic history writes, H2 schema
 * bootstrap, and connection-pool lifecycle. Stores indexed relational columns
 * alongside a serialized snapshot of the original immutable UC15 audit entity.
 */
public final class QuantityMeasurementDatabaseRepository implements IQuantityMeasurementRepository {
    private static final Logger LOG = Logger.getLogger(QuantityMeasurementDatabaseRepository.class.getName());
    private final ConnectionPool pool;
    private final boolean ownsPool;

    public QuantityMeasurementDatabaseRepository(ConnectionPool pool) {
        this(pool, false);
    }

    public QuantityMeasurementDatabaseRepository(ConnectionPool pool, boolean ownsPool) {
        this.pool = Objects.requireNonNull(pool, "Connection pool required");
        this.ownsPool = ownsPool;
        initializeSchema();
    }

    private void initializeSchema() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("db/schema.sql")) {
            if (stream == null) throw new DatabaseException("Missing db/schema.sql");
            String sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection connection = pool.getConnection();
                 Statement statement = connection.createStatement()) {
                for (String command : sql.split(";")) {
                    if (!command.isBlank()) statement.execute(command.trim());
                }
            }
            LOG.info("Quantity measurement database schema initialized");
        } catch (SQLException | IOException ex) {
            throw new DatabaseException("Unable to initialize database schema", ex);
        }
    }

    private byte[] encode(QuantityMeasurementEntity entity) {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream();
             ObjectOutputStream stream = new ObjectOutputStream(buffer)) {
            stream.writeObject(entity);
            return buffer.toByteArray();
        } catch (IOException ex) {
            throw new DatabaseException("Unable to serialize measurement", ex);
        }
    }

    private QuantityMeasurementEntity decode(byte[] bytes) {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            Object value = input.readObject();
            if (!(value instanceof QuantityMeasurementEntity)) {
                throw new DatabaseException("Invalid measurement record in database");
            }
            return (QuantityMeasurementEntity) value;
        } catch (IOException | ClassNotFoundException ex) {
            throw new DatabaseException("Unable to deserialize measurement record", ex);
        }
    }

    private String measurementType(QuantityMeasurementEntity entity) {
        return entity.getFirstOperand() == null ? null
                : entity.getFirstOperand().getMeasurementType();
    }

    @Override public QuantityMeasurementEntity save(QuantityMeasurementEntity entity) {
        Objects.requireNonNull(entity, "Entity required");
        final String insert = "INSERT INTO quantity_measurement_entity "
                + "(id,operation_type,measurement_type,created_at,error_message,entity_payload) "
                + "VALUES (?,?,?,?,?,?)";
        final String audit = "INSERT INTO quantity_measurement_history "
                + "(measurement_id,action) VALUES (?,?)";
        try (Connection connection = pool.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement first = connection.prepareStatement(insert);
                 PreparedStatement second = connection.prepareStatement(audit)) {
                first.setString(1, entity.getId());
                first.setString(2, entity.getOperation());
                first.setString(3, measurementType(entity));
                first.setTimestamp(4, Timestamp.from(entity.getCreatedAt()));
                first.setString(5, entity.getError());
                first.setBytes(6, encode(entity));
                first.executeUpdate();
                second.setString(1, entity.getId());
                second.setString(2, "INSERT");
                second.executeUpdate();
                connection.commit();
                return entity;
            } catch (Exception ex) {
                try { connection.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw new DatabaseException("Unable to save measurement transaction", ex);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Database save failed", ex);
        }
    }

    private List<QuantityMeasurementEntity> query(String sql, String parameter) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) statement.setString(1, parameter);
            try (ResultSet results = statement.executeQuery()) {
                List<QuantityMeasurementEntity> records = new ArrayList<>();
                while (results.next()) records.add(decode(results.getBytes("entity_payload")));
                return Collections.unmodifiableList(records);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Unable to retrieve measurement records", ex);
        }
    }

    @Override public List<QuantityMeasurementEntity> getAllMeasurements() {
        return query("SELECT entity_payload FROM quantity_measurement_entity ORDER BY created_at,id", null);
    }

    @Override public Optional<QuantityMeasurementEntity> findById(String id) {
        if (id == null) return Optional.empty();
        List<QuantityMeasurementEntity> records = query(
                "SELECT entity_payload FROM quantity_measurement_entity WHERE id=?", id);
        return records.stream().findFirst();
    }

    @Override public List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        Objects.requireNonNull(operation, "Operation required");
        return query("SELECT entity_payload FROM quantity_measurement_entity "
                + "WHERE UPPER(operation_type)=UPPER(?) ORDER BY created_at,id", operation);
    }

    @Override public List<QuantityMeasurementEntity> getMeasurementsByType(String type) {
        Objects.requireNonNull(type, "Measurement type required");
        return query("SELECT entity_payload FROM quantity_measurement_entity "
                + "WHERE UPPER(measurement_type)=UPPER(?) ORDER BY created_at,id", type);
    }

    @Override public long getTotalCount() {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM quantity_measurement_entity");
             ResultSet results = statement.executeQuery()) {
            results.next();
            return results.getLong(1);
        } catch (SQLException ex) {
            throw new DatabaseException("Unable to count measurements", ex);
        }
    }

    /** Deletes records and their FK-cascaded audit history in one transaction. */
    @Override public void deleteAll() {
        try (Connection connection = pool.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM quantity_measurement_entity")) {
                statement.executeUpdate();
                connection.commit();
            } catch (SQLException ex) {
                try { connection.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw new DatabaseException("Unable to delete measurements", ex);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Unable to delete measurement history", ex);
        }
    }

    @Override public String getPoolStatistics() { return pool.getStatistics(); }
    @Override public void releaseResources() { if (ownsPool) pool.close(); }
}
