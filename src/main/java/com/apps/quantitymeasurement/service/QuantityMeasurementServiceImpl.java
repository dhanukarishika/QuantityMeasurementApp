package com.apps.quantitymeasurement.service;

import com.apps.quantitymeasurement.*;
import com.apps.quantitymeasurement.exceptions.QuantityMeasurementException;
import com.apps.quantitymeasurement.model.*;
import com.apps.quantitymeasurement.repository.IQuantityMeasurementRepository;
import org.springframework.stereotype.Service;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Service orchestrates conversion, arithmetic and audit logging.
 * Quantity<U> retains the existing tested mathematical behavior for UC1-UC14.
 */
@Service
public final class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {
    private final IQuantityMeasurementRepository repository;

    public QuantityMeasurementServiceImpl(IQuantityMeasurementRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository required");
    }

    private IMeasurable resolveUnit(QuantityDTO dto) {
        Objects.requireNonNull(dto, "Quantity input required");
        String type = dto.getMeasurementType();
        String name = dto.getUnit();
        try {
            switch (type) {
                case "LENGTH": return LengthUnit.valueOf(name);
                case "WEIGHT": return WeightUnit.valueOf(name);
                case "VOLUME": return VolumeUnit.valueOf(name);
                case "TEMPERATURE": return TemperatureUnit.valueOf(name);
                default: throw new IllegalArgumentException("Unsupported measurement category: " + type);
            }
        } catch (IllegalArgumentException ex) {
            throw new QuantityMeasurementException("Invalid " + type + " unit: " + name, ex);
        }
    }

    private String typeOf(IMeasurable unit) {
        if (unit instanceof LengthUnit) return "LENGTH";
        if (unit instanceof WeightUnit) return "WEIGHT";
        if (unit instanceof VolumeUnit) return "VOLUME";
        if (unit instanceof TemperatureUnit) return "TEMPERATURE";
        throw new QuantityMeasurementException("Unsupported unit category");
    }

    private QuantityDTO toDto(Quantity<?> quantity) {
        return new QuantityDTO(quantity.getValue(), quantity.getUnit().getUnitName(),
                typeOf(quantity.getUnit()));
    }

    private Quantity<IMeasurable> toQuantity(QuantityDTO dto) {
        IMeasurable unit = resolveUnit(dto);
        QuantityModel<IMeasurable> model = new QuantityModel<>(dto.getValue(), unit);
        return model.toQuantity();
    }

    private Quantity<IMeasurable> validated(QuantityDTO first, QuantityDTO second) {
        Quantity<IMeasurable> left = toQuantity(first);
        Quantity<IMeasurable> right = toQuantity(second);
        if (left.getUnit().getClass() != right.getUnit().getClass())
            throw new QuantityMeasurementException("Incompatible measurement categories");
        return left;
    }

    private IMeasurable targetUnit(QuantityDTO input, String target) {
        return resolveUnit(new QuantityDTO(input.getValue(),
                Objects.requireNonNull(target, "Target unit required"), input.getMeasurementType()));
    }

    private QuantityMeasurementEntity execute(String op, QuantityDTO first,
                                              QuantityDTO second, Supplier<QuantityMeasurementEntity> operation) {
        QuantityMeasurementEntity record;
        try {
            record = operation.get();
        } catch (RuntimeException ex) {
            record = QuantityMeasurementEntity.failure(op, first, second,
                    ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
        }
        return repository.save(record);
    }

    @Override public QuantityMeasurementEntity compare(QuantityDTO first, QuantityDTO second) {
        return execute("COMPARE", first, second, () -> {
            Quantity<IMeasurable> left = validated(first, second);
            return QuantityMeasurementEntity.comparison(first, second, left.equals(toQuantity(second)));
        });
    }

    @Override public QuantityMeasurementEntity convert(QuantityDTO input, String target) {
        return execute("CONVERT", input, null, () -> {
            Quantity<IMeasurable> value = toQuantity(input);
            IMeasurable unit = targetUnit(input, target);
            return QuantityMeasurementEntity.converted("CONVERT", input, toDto(value.convertTo(unit)));
        });
    }

    private QuantityMeasurementEntity arithmetic(String op, QuantityDTO first, QuantityDTO second,
                                                  String target, boolean subtract) {
        return execute(op, first, second, () -> {
            Quantity<IMeasurable> left = validated(first, second);
            Quantity<IMeasurable> right = toQuantity(second);
            IMeasurable unit = target == null ? left.getUnit() : targetUnit(first, target);
            Quantity<IMeasurable> result = subtract ? left.subtract(right, unit) : left.add(right, unit);
            return QuantityMeasurementEntity.arithmetic(op, first, second, toDto(result));
        });
    }

    @Override public QuantityMeasurementEntity add(QuantityDTO first, QuantityDTO second, String target) {
        return arithmetic("ADD", first, second, target, false);
    }

    @Override public QuantityMeasurementEntity subtract(QuantityDTO first, QuantityDTO second, String target) {
        return arithmetic("SUBTRACT", first, second, target, true);
    }

    @Override public QuantityMeasurementEntity divide(QuantityDTO first, QuantityDTO second) {
        return execute("DIVIDE", first, second, () -> {
            Quantity<IMeasurable> left = validated(first, second);
            return QuantityMeasurementEntity.scalar("DIVIDE", first, second,
                    left.divide(toQuantity(second)));
        });
    }
}
