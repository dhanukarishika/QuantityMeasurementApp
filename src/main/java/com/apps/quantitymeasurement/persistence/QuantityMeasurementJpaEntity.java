package com.apps.quantitymeasurement.persistence;

import jakarta.persistence.*;
import java.time.Instant;

/** JPA audit record with indexed query columns and a lossless legacy record snapshot. */
@Entity
@Table(name = "quantity_operation_records", indexes = {
        @Index(name = "idx_jpa_operation", columnList = "operation"),
        @Index(name = "idx_jpa_type", columnList = "measurementType"),
        @Index(name = "idx_jpa_created", columnList = "createdAt")
})
public class QuantityMeasurementJpaEntity {
    @Id @Column(length = 36, nullable = false)
    private String id;
    @Column(nullable = false, length = 32)
    private String operation;
    @Column(length = 32)
    private String measurementType;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private boolean error;
    @Column(length = 2048)
    private String errorMessage;
    @Lob @Column(nullable = false)
    private byte[] payload;

    protected QuantityMeasurementJpaEntity() { }

    public QuantityMeasurementJpaEntity(String id, String operation, String measurementType,
                                        Instant createdAt, boolean error, String errorMessage, byte[] payload) {
        this.id = id;
        this.operation = operation;
        this.measurementType = measurementType;
        this.createdAt = createdAt;
        this.error = error;
        this.errorMessage = errorMessage;
        this.payload = payload.clone();
    }
    public String getId() { return id; }
    public String getOperation() { return operation; }
    public String getMeasurementType() { return measurementType; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isError() { return error; }
    public String getErrorMessage() { return errorMessage; }
    public byte[] getPayload() { return payload.clone(); }
}
