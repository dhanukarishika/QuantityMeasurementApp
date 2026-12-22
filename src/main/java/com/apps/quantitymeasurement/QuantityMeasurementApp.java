package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.LengthUnit;
import java.util.Objects;

/** Demonstrates unit equality and conversion for UC1 through UC14. */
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

    public static void main(String[] args) {
        System.out.println("12 Inches to Feet (enum): " + LengthUnit.INCHES.convertToBaseUnit(12.0));
        demonstrateFeetEquality();
        demonstrateInchesEquality();
        demonstrateFeetInchesComparison();
        System.out.println("Yards to Feet: Equal (" +
                demonstrateLengthComparison(1.0, LengthUnit.YARDS, 3.0, LengthUnit.FEET) + ")");
        System.out.println("Yards to Inches: Equal (" +
                demonstrateLengthComparison(1.0, LengthUnit.YARDS, 36.0, LengthUnit.INCHES) + ")");
        System.out.println("Centimeters to Centimeters: Equal (" +
                demonstrateLengthComparison(2.0, LengthUnit.CENTIMETERS, 2.0, LengthUnit.CENTIMETERS) + ")");
        System.out.println("Centimeters to Inches: Equal (" +
                demonstrateLengthComparison(1.0, LengthUnit.CENTIMETERS, 0.393701, LengthUnit.INCHES) + ")");

        System.out.println("1 Feet to Inches: " + Length.convert(1.0, LengthUnit.FEET, LengthUnit.INCHES));
        System.out.println("3 Yards to Feet: " + Length.convert(3.0, LengthUnit.YARDS, LengthUnit.FEET));
        System.out.println("36 Inches to Yards: " + Length.convert(36.0, LengthUnit.INCHES, LengthUnit.YARDS));
        System.out.println("1 Centimeter to Inches: " +
                demonstrateLengthConversion(1.0, LengthUnit.CENTIMETERS, LengthUnit.INCHES).getValue());
        System.out.println("0 Feet to Inches: " +
                demonstrateLengthConversion(new Length(0.0, LengthUnit.FEET), LengthUnit.INCHES).getValue());

        System.out.println("1 Foot + 12 Inches = " + demonstrateLengthAddition(
                new Length(1.0, LengthUnit.FEET), new Length(12.0, LengthUnit.INCHES)));
        System.out.println("1 Yard + 3 Feet = " + demonstrateLengthAddition(
                new Length(1.0, LengthUnit.YARDS), new Length(3.0, LengthUnit.FEET)));
        System.out.println("1 Foot + 12 Inches in Yards = " +
                demonstrateLengthAddition(new Length(1.0, LengthUnit.FEET),
                        new Length(12.0, LengthUnit.INCHES), LengthUnit.YARDS));
        System.out.println("5 Feet - 2 Feet in Inches = " +
                demonstrateLengthAddition(5.0, LengthUnit.FEET,
                        -2.0, LengthUnit.FEET, LengthUnit.INCHES));
        System.out.println("Weight: 1 kg == 1000 g: " +
                demonstrateWeightComparison(1.0, WeightUnit.KILOGRAM, 1000.0, WeightUnit.GRAM));
        System.out.println("Weight: 1 kg in grams: " +
                demonstrateWeightConversion(1.0, WeightUnit.KILOGRAM, WeightUnit.GRAM));
        System.out.println("Weight: 1 kg + 1000 g: " +
                demonstrateWeightAddition(new Weight(1.0, WeightUnit.KILOGRAM),
                        new Weight(1000.0, WeightUnit.GRAM)));
        System.out.println("Weight: 1 lb + 453.592 g in pounds: " +
                demonstrateWeightAddition(new Weight(1.0, WeightUnit.POUND),
                        new Weight(453.592, WeightUnit.GRAM), WeightUnit.POUND));
        Quantity<LengthUnit> feet = new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> inches = new Quantity<>(12.0, LengthUnit.INCHES);
        Quantity<WeightUnit> kilos = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> grams = new Quantity<>(1000.0, WeightUnit.GRAM);
        System.out.println("Generic length equality: " + demonstrateEquality(feet, inches));
        System.out.println("Generic weight equality: " + demonstrateEquality(kilos, grams));
        System.out.println("Generic length conversion: " + demonstrateConversion(feet, LengthUnit.INCHES));
        System.out.println("Generic weight addition: " + demonstrateAddition(kilos, grams));
        System.out.println("10 feet - 6 inches: " + demonstrateSubtraction(
                new Quantity<>(10, LengthUnit.FEET), new Quantity<>(6, LengthUnit.INCHES)));
        System.out.println("10 feet - 6 inches (inches): " + demonstrateSubtraction(
                new Quantity<>(10, LengthUnit.FEET), new Quantity<>(6, LengthUnit.INCHES),
                LengthUnit.INCHES));
        System.out.println("10 kg / 5 kg: " + demonstrateDivision(
                new Quantity<>(10, WeightUnit.KILOGRAM), new Quantity<>(5, WeightUnit.KILOGRAM)));
        System.out.println("5 litres - 500 millilitres: " + demonstrateSubtraction(
                new Quantity<>(5, VolumeUnit.LITRE), new Quantity<>(500, VolumeUnit.MILLILITRE)));
        Quantity<TemperatureUnit> zeroC = new Quantity<>(0.0, TemperatureUnit.CELSIUS);
        Quantity<TemperatureUnit> freezingF = new Quantity<>(32.0, TemperatureUnit.FAHRENHEIT);
        System.out.println("0 Celsius equals 32 Fahrenheit: " +
                demonstrateEquality(zeroC, freezingF));
        System.out.println("100 Celsius to Fahrenheit: " +
                demonstrateConversion(new Quantity<>(100.0, TemperatureUnit.CELSIUS),
                        TemperatureUnit.FAHRENHEIT));
        System.out.println("0 Celsius to Kelvin: " +
                demonstrateConversion(zeroC, TemperatureUnit.KELVIN));
        try {
            demonstrateAddition(zeroC, new Quantity<>(50.0, TemperatureUnit.CELSIUS));
        } catch (UnsupportedOperationException ex) {
            System.out.println("Temperature addition rejected: " + ex.getMessage());
        }
    }
}
