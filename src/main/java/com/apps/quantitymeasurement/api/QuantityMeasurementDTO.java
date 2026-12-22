package com.apps.quantitymeasurement.api;

import com.apps.quantitymeasurement.model.QuantityDTO;
import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import java.time.Instant;
import java.util.List;

/** Explicit REST response, decoupled from the JPA entity and legacy audit record. */
public class QuantityMeasurementDTO {
    private String id;
    private Instant createdAt;
    private String operation;
    private Double thisValue;
    private String thisUnit;
    private String thisMeasurementType;
    private Double thatValue;
    private String thatUnit;
    private String thatMeasurementType;
    private Double resultValue;
    private String resultUnit;
    private String resultMeasurementType;
    private String resultString;
    private String errorMessage;
    private boolean error;

    public QuantityMeasurementDTO() { }
    public static QuantityMeasurementDTO fromEntity(QuantityMeasurementEntity entity) {
        QuantityMeasurementDTO out = new QuantityMeasurementDTO();
        out.id = entity.getId();
        out.createdAt = entity.getCreatedAt();
        out.operation = entity.getOperation();
        if (entity.getFirstOperand() != null) {
            QuantityDTO q = entity.getFirstOperand();
            out.thisValue = q.getValue(); out.thisUnit = q.getUnit();
            out.thisMeasurementType = q.getMeasurementType();
        }
        if (entity.getSecondOperand() != null) {
            QuantityDTO q = entity.getSecondOperand();
            out.thatValue = q.getValue(); out.thatUnit = q.getUnit();
            out.thatMeasurementType = q.getMeasurementType();
        }
        if (entity.getResultQuantity() != null) {
            QuantityDTO q = entity.getResultQuantity();
            out.resultValue = q.getValue(); out.resultUnit = q.getUnit();
            out.resultMeasurementType = q.getMeasurementType();
        } else if (entity.getScalarResult() != null) {
            out.resultValue = entity.getScalarResult();
        }
        if (entity.getEqualityResult() != null) out.resultString = entity.getEqualityResult().toString();
        out.errorMessage = entity.getError();
        out.error = entity.hasError();
        return out;
    }

    public static List<QuantityMeasurementDTO> fromEntityList(List<QuantityMeasurementEntity> entities) {
        return entities.stream().map(QuantityMeasurementDTO::fromEntity).toList();
    }
    public String getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getOperation() { return operation; }
    public Double getThisValue() { return thisValue; }
    public String getThisUnit() { return thisUnit; }
    public String getThisMeasurementType() { return thisMeasurementType; }
    public Double getThatValue() { return thatValue; }
    public String getThatUnit() { return thatUnit; }
    public String getThatMeasurementType() { return thatMeasurementType; }
    public Double getResultValue() { return resultValue; }
    public String getResultUnit() { return resultUnit; }
    public String getResultMeasurementType() { return resultMeasurementType; }
    public String getResultString() { return resultString; }
    public String getErrorMessage() { return errorMessage; }
    public boolean isError() { return error; }
}
