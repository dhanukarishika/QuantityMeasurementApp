package com.apps.quantitymeasurement.persistence;

import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.repository.IQuantityMeasurementRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.util.*;

/**
 * Adapts existing UC15 service contracts to Spring Data JPA.
 * The JPA table stores searchable fields and a lossless immutable audit snapshot.
 */
@Repository
@Primary
public class QuantityMeasurementJpaAdapter implements IQuantityMeasurementRepository {
    private final QuantityMeasurementJpaRepository repository;

    public QuantityMeasurementJpaAdapter(QuantityMeasurementJpaRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    private byte[] serialize(QuantityMeasurementEntity record) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(record);
            return bytes.toByteArray();
        } catch (IOException error) {
            throw new IllegalStateException("Unable to encode measurement", error);
        }
    }

    private QuantityMeasurementEntity deserialize(QuantityMeasurementJpaEntity entity) {
        try (ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(entity.getPayload()))) {
            return (QuantityMeasurementEntity) input.readObject();
        } catch (IOException | ClassNotFoundException error) {
            throw new IllegalStateException("Unable to decode measurement", error);
        }
    }

    @Override @Transactional
    public QuantityMeasurementEntity save(QuantityMeasurementEntity record) {
        Objects.requireNonNull(record, "Measurement record required");
        String type = record.getFirstOperand() == null ? null :
                record.getFirstOperand().getMeasurementType();
        repository.save(new QuantityMeasurementJpaEntity(
                record.getId(), record.getOperation(), type, record.getCreatedAt(),
                record.hasError(), record.getError(), serialize(record)));
        return record;
    }

    @Override @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getAllMeasurements() {
        return repository.findAllByOrderByCreatedAtAsc().stream().map(this::deserialize).toList();
    }

    @Override @Transactional(readOnly = true)
    public Optional<QuantityMeasurementEntity> findById(String id) {
        return id == null ? Optional.empty() : repository.findById(id).map(this::deserialize);
    }

    @Override @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        return repository.findByOperationIgnoreCaseOrderByCreatedAtAsc(operation)
                .stream().map(this::deserialize).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getMeasurementsByType(String type) {
        return repository.findByMeasurementTypeIgnoreCaseOrderByCreatedAtAsc(
                canonicalType(type)).stream().map(this::deserialize).toList();
    }

    private String canonicalType(String type) {
        return type == null ? "" : switch (type.toUpperCase(java.util.Locale.ROOT)) {
            case "LENGTHUNIT" -> "LENGTH";
            case "WEIGHTUNIT" -> "WEIGHT";
            case "VOLUMEUNIT" -> "VOLUME";
            case "TEMPERATUREUNIT" -> "TEMPERATURE";
            default -> type;
        };
    }

    public List<QuantityMeasurementEntity> getErroredMeasurements() {
        return repository.findByErrorTrueOrderByCreatedAtAsc().stream()
                .map(this::deserialize).toList();
    }

    public long countByOperation(String operation) {
        return repository.countByOperationIgnoreCase(operation);
    }

    @Override @Transactional(readOnly = true)
    public long getTotalCount() { return repository.count(); }

    @Override @Transactional
    public void deleteAll() { repository.deleteAllInBatch(); }
}
