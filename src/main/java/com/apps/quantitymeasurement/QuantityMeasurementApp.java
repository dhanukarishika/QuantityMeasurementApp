package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;

/** Demonstrates length equality after consolidating measurement units (UC1-UC4). */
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

    /** Compare any supported pair without introducing separate unit-specific classes. */
    public static boolean demonstrateLengthComparison(double firstValue, LengthUnit firstUnit,
                                                      double secondValue, LengthUnit secondUnit) {
        return demonstrateLengthEquality(
                new Length(firstValue, firstUnit),
                new Length(secondValue, secondUnit));
    }

    public static void main(String[] args) {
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
    }
}
