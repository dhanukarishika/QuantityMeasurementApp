package com.apps.quantitymeasurement.repository;

import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.exceptions.QuantityMeasurementException;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Thread-safe singleton cache backed by a serialized snapshot on disk. */
public final class QuantityMeasurementCacheRepository implements IQuantityMeasurementRepository {
    private static final QuantityMeasurementCacheRepository INSTANCE =
            new QuantityMeasurementCacheRepository(
                    Paths.get(System.getProperty("user.home"), ".quantity-measurement", "history.ser"));
    private final Path storePath;
    private final List<QuantityMeasurementEntity> records = new ArrayList<>();

    private QuantityMeasurementCacheRepository(Path storePath) {
        this.storePath = Objects.requireNonNull(storePath);
        loadFromDisk();
    }

    public static QuantityMeasurementCacheRepository getInstance() { return INSTANCE; }

    /** Testable independent store, without changing the production singleton. */
    public static IQuantityMeasurementRepository forFile(Path file) {
        return new QuantityMeasurementCacheRepository(file);
    }

    @Override public synchronized QuantityMeasurementEntity save(QuantityMeasurementEntity entity) {
        Objects.requireNonNull(entity, "Entity required");
        records.add(entity);
        try {
            saveToDisk();
        } catch (RuntimeException ex) {
            records.remove(records.size() - 1);
            throw ex;
        }
        return entity;
    }

    @Override public synchronized List<QuantityMeasurementEntity> getAllMeasurements() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }

    @Override public synchronized Optional<QuantityMeasurementEntity> findById(String id) {
        return records.stream().filter(entity -> entity.getId().equals(id)).findFirst();
    }

    @Override public synchronized void deleteAll() {
        List<QuantityMeasurementEntity> backup = new ArrayList<>(records);
        records.clear();
        try { saveToDisk(); }
        catch (RuntimeException ex) { records.addAll(backup); throw ex; }
    }


    private synchronized void saveToDisk() {
        try {
            Path absolute = storePath.toAbsolutePath();
            Path parent = absolute.getParent();
            if (parent != null) Files.createDirectories(parent);
            Path temp = Files.createTempFile(parent, "quantity-", ".tmp");
            try {
                try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                    output.writeObject(new ArrayList<>(records));
                }
                try {
                    Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException ex) {
            throw new QuantityMeasurementException("Unable to persist measurement history", ex);
        }
    }

    @SuppressWarnings("unchecked")
    private synchronized void loadFromDisk() {
        if (!Files.exists(storePath)) return;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(storePath))) {
            Object data = input.readObject();
            if (!(data instanceof List<?>))
                throw new QuantityMeasurementException("Invalid measurement history file");
            for (Object entity : (List<?>) data) {
                if (!(entity instanceof QuantityMeasurementEntity))
                    throw new QuantityMeasurementException("Invalid measurement record");
                records.add((QuantityMeasurementEntity) entity);
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new QuantityMeasurementException("Unable to load measurement history", ex);
        }
    }
}
