package com.apps.quantitymeasurement.api;

import com.apps.quantitymeasurement.model.QuantityDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Jackson-friendly request format matching the UC17 assignment. */
public class QuantityInputDTO {
    @NotNull @Valid
    private InputQuantity thisQuantityDTO;
    @Valid
    private InputQuantity thatQuantityDTO;
    private String targetUnit;

    public QuantityInputDTO() { }
    public InputQuantity getThisQuantityDTO() { return thisQuantityDTO; }
    public InputQuantity getThatQuantityDTO() { return thatQuantityDTO; }
    public String getTargetUnit() { return targetUnit; }
    public void setThisQuantityDTO(InputQuantity value) { thisQuantityDTO = value; }
    public void setThatQuantityDTO(InputQuantity value) { thatQuantityDTO = value; }
    public void setTargetUnit(String value) { targetUnit = value; }

    public static class InputQuantity {
        @NotNull private Double value;
        @NotBlank private String unit;
        @NotBlank private String measurementType;
        public InputQuantity() { }
        public Double getValue() { return value; }
        public String getUnit() { return unit; }
        public String getMeasurementType() { return measurementType; }
        public void setValue(Double value) { this.value = value; }
        public void setUnit(String unit) { this.unit = unit; }
        public void setMeasurementType(String measurementType) { this.measurementType = measurementType; }

        public QuantityDTO toLegacyDTO() {
            if (value == null || unit == null || measurementType == null) {
                throw new IllegalArgumentException("Quantity value, unit and category are required");
            }
            String canonical = switch (measurementType.trim().toUpperCase(java.util.Locale.ROOT)) {
                case "LENGTH", "LENGTHUNIT" -> "LENGTH";
                case "WEIGHT", "WEIGHTUNIT" -> "WEIGHT";
                case "VOLUME", "VOLUMEUNIT" -> "VOLUME";
                case "TEMPERATURE", "TEMPERATUREUNIT" -> "TEMPERATURE";
                default -> measurementType;
            };
            return new QuantityDTO(value, unit, canonical);
        }
    }
}
