package com.apps.quantitymeasurement;

/** Equality comparisons for feet and inches, treated as separate units (UC1-UC2). */
public class QuantityMeasurementApp {

    /** An immutable measurement expressed in feet. */
    public static final class Feet {
        private final double value;

        public Feet(double value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Feet other = (Feet) obj;
            return Double.compare(value, other.value) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(value);
        }
    }

    /** An immutable measurement expressed in inches. */
    public static final class Inches {
        private final double value;

        public Inches(double value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Inches other = (Inches) obj;
            return Double.compare(value, other.value) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(value);
        }
    }

    /** Demonstrate equality of two hard-coded feet measurements. */
    public static void demonstrateFeetEquality() {
        Feet first = new Feet(1.0);
        Feet second = new Feet(1.0);
        System.out.println("Feet: Equal (" + first.equals(second) + ")");
    }

    /** Demonstrate equality of two hard-coded inch measurements. */
    public static void demonstrateInchesEquality() {
        Inches first = new Inches(1.0);
        Inches second = new Inches(1.0);
        System.out.println("Inches: Equal (" + first.equals(second) + ")");
    }

    public static void main(String[] args) {
        demonstrateFeetEquality();
        demonstrateInchesEquality();
    }
}
