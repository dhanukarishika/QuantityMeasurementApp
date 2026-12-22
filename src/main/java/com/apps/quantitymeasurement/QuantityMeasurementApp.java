package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.LengthUnit;
import java.util.Objects;

/** Demonstrates unit equality and conversion for UC1 through UC16. */
public class QuantityMeasurementApp {

    /** Keeps the UC1/UC2 API working while sharing one equality implementation. */
    private abstract static class LegacyMeasurement {
        private final Length length;

        private LegacyMeasurement(double value, LengthUnit unit) {
            this.length = new Length(value, unit);
        }

        @Override
        public final boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            LegacyMeasurement other = (LegacyMeasurement) obj;
            return length.equals(other.length);
        }

        @Override
        public final int hashCode() {
            return length.hashCode();
        }
    }

    /** Backward-compatible feet measurement for UC1 tests. */
    public static final class Feet extends LegacyMeasurement {
        public Feet(double value) {
            super(value, LengthUnit.FEET);
        }
    }

    /** Backward-compatible inches measurement for UC2 tests. */
    public static final class Inches extends LegacyMeasurement {
        public Inches(double value) {
            super(value, LengthUnit.INCHES);
        }
    }

    public static boolean demonstrateLengthEquality(Length first, Length second) {
        return first.equals(second);
    }

    public static void demonstrateFeetEquality() {
        System.out.println("Feet: Equal (" + demonstrateLengthEquality(
                new Length(1.0, LengthUnit.FEET),
                new Length(1.0, LengthUnit.FEET)) + ")");
    }

    public static void demonstrateInchesEquality() {
        System.out.println("Inches: Equal (" + demonstrateLengthEquality(
                new Length(1.0, LengthUnit.INCHES),
                new Length(1.0, LengthUnit.INCHES)) + ")");
    }

    public static void demonstrateFeetInchesComparison() {
        System.out.println("Feet to Inches: Equal (" + demonstrateLengthEquality(
                new Length(1.0, LengthUnit.FEET),
                new Length(12.0, LengthUnit.INCHES)) + ")");
    }

    /** Compare any supported unit pair without separate unit-specific classes. */
    public static boolean demonstrateLengthComparison(double firstValue, LengthUnit firstUnit,
                                                      double secondValue, LengthUnit secondUnit) {
        return demonstrateLengthEquality(
                new Length(firstValue, firstUnit),
                new Length(secondValue, secondUnit));
    }

    /**
     * Demonstrates conversion from a numeric value and its unit.
     * @return newly converted immutable Length
     */
    public static Length demonstrateLengthConversion(double value, LengthUnit fromUnit,
                                                     LengthUnit toUnit) {
        return new Length(value, fromUnit).convertTo(toUnit);
    }

    /**
     * Overloaded conversion demonstration for an existing Length object.
     * @return newly converted immutable Length
     */
    public static Length demonstrateLengthConversion(Length length, LengthUnit toUnit) {
        return Objects.requireNonNull(length, "Length is required").convertTo(toUnit);
    }

    /** Adds the second length to the first, returning a new length in the first unit. */
    public static Length demonstrateLengthAddition(Length first, Length second) {
        if (first == null) {
            throw new IllegalArgumentException("First length must not be null");
        }
        return first.add(second);
    }

    /** Overloaded demonstration using raw values and units. */
    public static Length demonstrateLengthAddition(double firstValue, LengthUnit firstUnit,
                                                   double secondValue, LengthUnit secondUnit) {
        return demonstrateLengthAddition(new Length(firstValue, firstUnit),
                                         new Length(secondValue, secondUnit));
    }

    /**
     * Demonstrates addition with an explicitly selected result unit.
     * Keeps UC6's two-argument overload unchanged.
     */
    public static Length demonstrateLengthAddition(Length first, Length second,
                                                   LengthUnit targetUnit) {
        if (first == null) {
            throw new IllegalArgumentException("First length must not be null");
        }
        return first.add(second, targetUnit);
    }

    /** Overload for raw values when the caller supplies a result unit. */
    public static Length demonstrateLengthAddition(double firstValue, LengthUnit firstUnit,
                                                   double secondValue, LengthUnit secondUnit,
                                                   LengthUnit targetUnit) {
        return demonstrateLengthAddition(new Length(firstValue, firstUnit),
                new Length(secondValue, secondUnit), targetUnit);
    }

    /** Compare two weights without mixing length and weight categories. */
    public static boolean demonstrateWeightEquality(Weight first, Weight second) {
        return Objects.requireNonNull(first, "First weight is required").equals(second);
    }

    /** Compare two raw weight values with their weight units. */
    public static boolean demonstrateWeightComparison(double firstValue, WeightUnit firstUnit,
                                                      double secondValue, WeightUnit secondUnit) {
        return demonstrateWeightEquality(new Weight(firstValue, firstUnit),
                new Weight(secondValue, secondUnit));
    }

    /** Convert a raw weight value to another unit. */
    public static Weight demonstrateWeightConversion(double value, WeightUnit fromUnit,
                                                      WeightUnit targetUnit) {
        return new Weight(value, fromUnit).convertTo(targetUnit);
    }

    /** Convert an existing immutable weight to another unit. */
    public static Weight demonstrateWeightConversion(Weight weight, WeightUnit targetUnit) {
        return Objects.requireNonNull(weight, "Weight is required").convertTo(targetUnit);
    }

    /** Add two weights using the first operand's unit. */
    public static Weight demonstrateWeightAddition(Weight first, Weight second) {
        return Weight.add(first, second);
    }

    /** Add two weights into an explicitly requested result unit. */
    public static Weight demonstrateWeightAddition(Weight first, Weight second,
                                                    WeightUnit targetUnit) {
        return Weight.add(first, second, targetUnit);
    }

    /** Generic equality demonstration for any measurement category. */
    public static <U extends IMeasurable> boolean demonstrateEquality(
            Quantity<U> first, Quantity<U> second) {
        return Objects.requireNonNull(first, "First quantity is required").equals(second);
    }

    /** Generic conversion demonstration for any compatible unit enum. */
    public static <U extends IMeasurable> Quantity<U> demonstrateConversion(
            Quantity<U> quantity, U target) {
        return Objects.requireNonNull(quantity, "Quantity is required").convertTo(target);
    }

    /** Generic addition demonstration, result in first operand's unit. */
    public static <U extends IMeasurable> Quantity<U> demonstrateAddition(
            Quantity<U> first, Quantity<U> second) {
        return Objects.requireNonNull(first, "First quantity is required").add(second);
    }

    /** Generic addition demonstration with explicit target unit. */
    public static <U extends IMeasurable> Quantity<U> demonstrateAddition(
            Quantity<U> first, Quantity<U> second, U target) {
        return Objects.requireNonNull(first, "First quantity is required").add(second, target);
    }

    /** Generic subtraction, returning the difference in the first unit. */
    public static <U extends IMeasurable> Quantity<U> demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second) {
        return Objects.requireNonNull(first, "First quantity is required").subtract(second);
    }

    /** Generic subtraction with an explicitly selected result unit. */
    public static <U extends IMeasurable> Quantity<U> demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second, U target) {
        return Objects.requireNonNull(first, "First quantity is required").subtract(second, target);
    }

    /** Generic division returning a dimensionless double. */
    public static <U extends IMeasurable> double demonstrateDivision(
            Quantity<U> first, Quantity<U> second) {
        return Objects.requireNonNull(first, "First quantity is required").divide(second);
    }

    /** UC15 composition root: instantiate layers and delegate through the controller. */
    public static void main(String[] args) {
        com.apps.quantitymeasurement.util.ApplicationConfig config =
                new com.apps.quantitymeasurement.util.ApplicationConfig();
        java.util.logging.Logger logger =
                java.util.logging.Logger.getLogger(QuantityMeasurementApp.class.getName());
        try (com.apps.quantitymeasurement.repository.IQuantityMeasurementRepository repository =
                     com.apps.quantitymeasurement.repository.QuantityMeasurementRepositoryFactory.create(config)) {
        logger.info("Starting quantity application with " + config.repositoryType() + " repository");
        com.apps.quantitymeasurement.service.IQuantityMeasurementService service =
                new com.apps.quantitymeasurement.service.QuantityMeasurementServiceImpl(repository);
        com.apps.quantitymeasurement.controller.QuantityMeasurementController controller =
                new com.apps.quantitymeasurement.controller.QuantityMeasurementController(service);

        com.apps.quantitymeasurement.model.QuantityDTO foot =
                new com.apps.quantitymeasurement.model.QuantityDTO(1, "FEET", "LENGTH");
        com.apps.quantitymeasurement.model.QuantityDTO inches =
                new com.apps.quantitymeasurement.model.QuantityDTO(12, "INCHES", "LENGTH");
        System.out.println(controller.performComparison(foot, inches));
        System.out.println(controller.performAddition(foot, inches, "INCHES"));
        System.out.println(controller.performConversion(foot, "YARDS"));

        com.apps.quantitymeasurement.model.QuantityDTO celsius =
                new com.apps.quantitymeasurement.model.QuantityDTO(100, "CELSIUS", "TEMPERATURE");
        com.apps.quantitymeasurement.model.QuantityDTO fahrenheit =
                new com.apps.quantitymeasurement.model.QuantityDTO(50, "FAHRENHEIT", "TEMPERATURE");
        System.out.println(controller.performConversion(celsius, "FAHRENHEIT"));
        System.out.println(controller.performAddition(celsius, fahrenheit));
        logger.info("Recorded operations: " + repository.getTotalCount());
        logger.info(repository.getPoolStatistics());
        }
    }
}
