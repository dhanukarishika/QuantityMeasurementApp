package com.apps.quantitymeasurement.api;

import com.apps.quantitymeasurement.model.QuantityMeasurementEntity;
import com.apps.quantitymeasurement.persistence.QuantityMeasurementJpaAdapter;
import com.apps.quantitymeasurement.service.IQuantityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** UC17 Spring REST boundary; legacy console controller remains untouched. */
@RestController
@RequestMapping("/api/v1/quantities")
@Tag(name = "Quantity Measurements", description = "REST endpoints for measured quantities and history")
public class QuantityMeasurementRestController {
    private final IQuantityMeasurementService service;
    private final QuantityMeasurementJpaAdapter history;

    public QuantityMeasurementRestController(IQuantityMeasurementService service,
                                             QuantityMeasurementJpaAdapter history) {
        this.service = Objects.requireNonNull(service);
        this.history = Objects.requireNonNull(history);
    }

    private com.apps.quantitymeasurement.model.QuantityDTO first(QuantityInputDTO input) {
        if (input == null || input.getThisQuantityDTO() == null)
            throw new IllegalArgumentException("thisQuantityDTO is required");
        return input.getThisQuantityDTO().toLegacyDTO();
    }
    private com.apps.quantitymeasurement.model.QuantityDTO second(QuantityInputDTO input) {
        if (input == null || input.getThatQuantityDTO() == null)
            throw new IllegalArgumentException("thatQuantityDTO is required");
        return input.getThatQuantityDTO().toLegacyDTO();
    }
    private ResponseEntity<QuantityMeasurementDTO> result(QuantityMeasurementEntity record) {
        QuantityMeasurementDTO body = QuantityMeasurementDTO.fromEntity(record);
        return body.isError() ? ResponseEntity.badRequest().body(body) : ResponseEntity.ok(body);
    }

    @PostMapping(value="/compare", produces={"application/json", "application/xml"})
    @Operation(summary = "Compare two quantities of the same category")
    public ResponseEntity<QuantityMeasurementDTO> compare(@Valid @RequestBody QuantityInputDTO input) {
        return result(service.compare(first(input), second(input)));
    }

    @PostMapping(value="/convert", produces={"application/json", "application/xml"})
    @Operation(summary = "Convert one quantity to a target unit")
    public ResponseEntity<QuantityMeasurementDTO> convert(@Valid @RequestBody QuantityInputDTO input,
                                                        @RequestParam(required = false) String targetUnit) {
        String chosen = targetUnit != null ? targetUnit : input.getTargetUnit();
        if (chosen == null && input.getThatQuantityDTO() != null) chosen = input.getThatQuantityDTO().getUnit();
        if (chosen == null || chosen.isBlank()) throw new IllegalArgumentException("Target unit required");
        return result(service.convert(first(input), chosen));
    }

    @PostMapping(value="/add", produces={"application/json", "application/xml"})
    @Operation(summary = "Add two quantities")
    public ResponseEntity<QuantityMeasurementDTO> add(@Valid @RequestBody QuantityInputDTO input,
                                                    @RequestParam(required = false) String targetUnit) {
        return result(service.add(first(input), second(input),
                targetUnit != null ? targetUnit : input.getTargetUnit()));
    }

    @PostMapping(value="/subtract", produces={"application/json", "application/xml"})
    @Operation(summary = "Subtract two quantities")
    public ResponseEntity<QuantityMeasurementDTO> subtract(@Valid @RequestBody QuantityInputDTO input,
                                                         @RequestParam(required = false) String targetUnit) {
        return result(service.subtract(first(input), second(input),
                targetUnit != null ? targetUnit : input.getTargetUnit()));
    }

    @PostMapping(value="/divide", produces={"application/json", "application/xml"})
    @Operation(summary = "Divide two quantities; return a dimensionless ratio")
    public ResponseEntity<QuantityMeasurementDTO> divide(@Valid @RequestBody QuantityInputDTO input) {
        return result(service.divide(first(input), second(input)));
    }

    @GetMapping("/history/operation/{operation}")
    @Operation(summary = "Find operation history")
    public List<QuantityMeasurementDTO> historyByOperation(@PathVariable String operation) {
        return QuantityMeasurementDTO.fromEntityList(history.getMeasurementsByOperation(operation));
    }

    @GetMapping("/history/type/{type}")
    @Operation(summary = "Find history by measurement category")
    public List<QuantityMeasurementDTO> historyByType(@PathVariable String type) {
        return QuantityMeasurementDTO.fromEntityList(history.getMeasurementsByType(type));
    }

    @GetMapping("/history/errored")
    @Operation(summary = "Find failed operations")
    public List<QuantityMeasurementDTO> errorHistory() {
        return QuantityMeasurementDTO.fromEntityList(history.getErroredMeasurements());
    }

    @GetMapping("/history/{id}")
    @Operation(summary = "Retrieve one measurement operation by ID")
    public QuantityMeasurementDTO historyById(@PathVariable String id) {
        return QuantityMeasurementDTO.fromEntity(history.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Measurement not found")));
    }

    @GetMapping("/count/{operation}")
    @Operation(summary = "Count operations by type")
    public long countByOperation(@PathVariable String operation) {
        return history.countByOperation(operation);
    }

    @GetMapping("/history")
    @Operation(summary = "List all measurement operations")
    public List<QuantityMeasurementDTO> history() {
        return QuantityMeasurementDTO.fromEntityList(history.getAllMeasurements());
    }
}
