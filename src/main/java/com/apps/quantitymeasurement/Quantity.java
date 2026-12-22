package com.apps.quantitymeasurement;

import java.util.Objects;
import java.util.function.DoubleBinaryOperator;

/**
 * Generic immutable measurement with one implementation of equality, conversion
 * and addition for every compatible category of units.
 *
 * @param <U> unit type, e.g. LengthUnit or WeightUnit
 */
public final class Quantity<U extends IMeasurable> {
    private final double value;
    private final U unit;

    public Quantity(double value, U unit) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Quantity value must be finite");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Quantity unit must not be null");
        }
        this.value = value;
        this.unit = unit;
    }

    public double getValue() {
        return value;
    }

    public U getUnit() {
        return unit;
    }

    private void requireCompatible(IMeasurable otherUnit) {
        if (otherUnit == null || unit.getClass() != otherUnit.getClass()) {
            throw new IllegalArgumentException("Units belong to different measurement categories");
        }
    }

    /**
     * Returns a new instance in the target unit with full double precision.
     * No rounding is applied to actual measurement values.
     */
    public Quantity<U> convertTo(U target) {
        requireCompatible(target);
        if (unit == target) {
            return new Quantity<>(value, target);
        }
        double base = unit.convertToBaseUnit(value);
        return new Quantity<>(target.convertFromBaseUnit(base), target);
    }

    /**
     * Operation dispatch via a functional interface. All arithmetic shares the
     * same conversion and validation flow, while the enum owns the operation.
     */
    private enum ArithmeticOperation {
        ADD((left, right) -> left + right),
        SUBTRACT((left, right) -> left - right),
        DIVIDE((left, right) -> {
            if (right == 0.0) {
                throw new ArithmeticException("Cannot divide by zero quantity");
            }
            return left / right;
        });

        private final DoubleBinaryOperator calculation;

        ArithmeticOperation(DoubleBinaryOperator calculation) {
            this.calculation = calculation;
        }

        private double compute(double left, double right) {
            return calculation.applyAsDouble(left, right);
        }
    }

    /**
     * Centralized arithmetic validation. All operations reject missing or
     * incompatible operands. Addition/subtraction also validate target units.
     */
    private void validateArithmeticOperands(Quantity<U> other, U targetUnit,
                                            boolean targetUnitRequired) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity must not be null");
        }
        requireCompatible(other.unit);
        if (targetUnitRequired) {
            requireCompatible(targetUnit);
        }
        if (!Double.isFinite(value) || !Double.isFinite(other.value)) {
            throw new IllegalArgumentException("Quantity values must be finite");
        }
    }

    /**
     * Converts both quantities to their shared base unit and executes the
     * requested operation. Division produces a dimensionless scalar.
     */
    private double performBaseArithmetic(Quantity<U> other,
                                         ArithmeticOperation operation) {
        // The category decides whether this operation is meaningful.
        unit.validateOperationSupport(operation.name());
        double left = unit.convertToBaseUnit(value);
        double right = other.unit.convertToBaseUnit(other.value);
        if (operation == ArithmeticOperation.DIVIDE && other.value == 0.0) {
            throw new ArithmeticException("Cannot divide by zero quantity");
        }
        double result = operation.compute(left, right);
        if (!Double.isFinite(result)) {
            if (operation == ArithmeticOperation.DIVIDE) {
                throw new ArithmeticException("Division result exceeds double range");
            }
            throw new IllegalArgumentException(
                    operation == ArithmeticOperation.ADD
                            ? "Sum exceeds double range"
                            : "Difference exceeds double range");
        }
        return result;
    }

    /**
     * Match UC12's two-decimal subtraction rounding policy while retaining
     * large finite values without overflow of intermediate scaling.
     */
    private static double roundToTwoDecimals(double value) {
        if (Math.abs(value) > 1e14) {
            return value;
        }
        return Math.round(value * 100.0) / 100.0;
    }

    /** Add a compatible quantity, keeping this quantity's unit (UC6-UC12). */
    public Quantity<U> add(Quantity<U> other) {
        return add(other, unit);
    }

    /**
     * Add a compatible quantity and express the result in the selected unit.
     * Addition retains full output precision for UC1-UC12 compatibility.
     */
    public Quantity<U> add(Quantity<U> other, U target) {
        validateArithmeticOperands(other, target, true);
        return new Quantity<>(target.convertFromBaseUnit(
                performBaseArithmetic(other, ArithmeticOperation.ADD)), target);
    }

    /** Return a new difference in the first operand's unit (UC12). */
    public Quantity<U> subtract(Quantity<U> other) {
        return subtract(other, unit);
    }

    /**
     * Subtract two compatible quantities, converting to the chosen result unit
     * and applying UC12's two-decimal rounding policy.
     */
    public Quantity<U> subtract(Quantity<U> other, U target) {
        validateArithmeticOperands(other, target, true);
        double converted = target.convertFromBaseUnit(
                performBaseArithmetic(other, ArithmeticOperation.SUBTRACT));
        return new Quantity<>(roundToTwoDecimals(converted), target);
    }

    /**
     * Return an unrounded dimensionless ratio. Dividing by zero throws an
     * ArithmeticException; invalid operands throw IllegalArgumentException.
     */
    public double divide(Quantity<U> other) {
        validateArithmeticOperands(other, null, false);
        return performBaseArithmetic(other, ArithmeticOperation.DIVIDE);
    }

    /**
     * Equal quantities have the same canonical quantized base-unit key.
     * This makes equals transitive and hashCode consistent even when some
     * published cross-unit factors are approximate.
     */
    private double equalityKey() {
        double base = unit.convertToBaseUnit(value);
        double resolution = unit.equalityResolution();
        if (base == 0.0 || !Double.isFinite(base) ||
                Math.abs(base) >= 1e12 || Math.abs(base / resolution) >= 1e15) {
            return base;
        }
        return Math.rint(base / resolution) * resolution;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Quantity<?>)) {
            return false;
        }
        Quantity<?> other = (Quantity<?>) obj;
        return unit.getClass() == other.unit.getClass() &&
                Double.compare(equalityKey(), other.equalityKey()) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(unit.getClass(), Double.hashCode(equalityKey()));
    }

    @Override
    public String toString() {
        return "Quantity{value=" + value + ", unit=" + unit.getUnitName() + "}";
    }
}
