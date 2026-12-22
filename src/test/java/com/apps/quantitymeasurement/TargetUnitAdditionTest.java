package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** UC7 regression and explicit-result-unit addition tests. */
class TargetUnitAdditionTest {
    private static final double EPS = 1e-5;

    private static Length length(double value, LengthUnit unit) {
        return new Length(value, unit);
    }

    @Test void testAddition_ExplicitTargetUnit_Feet() {
        assertEquals(2.0, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES), LengthUnit.FEET).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_Inches() {
        assertEquals(24.0, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES), LengthUnit.INCHES).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_Yards() {
        assertEquals(2.0 / 3.0, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES), LengthUnit.YARDS).getValue(), EPS);
    }

    @Test void testAddition_ExplicitTargetUnit_Centimeters() {
        assertEquals(5.08, length(1, LengthUnit.INCHES)
                .add(length(1, LengthUnit.INCHES), LengthUnit.CENTIMETERS).getValue(), EPS);
    }

    @Test void testAddition_ExplicitTargetUnit_SameAsFirstOperand() {
        assertEquals(3.0, length(2, LengthUnit.YARDS)
                .add(length(3, LengthUnit.FEET), LengthUnit.YARDS).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_SameAsSecondOperand() {
        assertEquals(9.0, length(2, LengthUnit.YARDS)
                .add(length(3, LengthUnit.FEET), LengthUnit.FEET).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_Commutativity() {
        Length first = length(1, LengthUnit.FEET);
        Length second = length(12, LengthUnit.INCHES);
        assertEquals(Length.add(first, second, LengthUnit.YARDS),
                Length.add(second, first, LengthUnit.YARDS));
    }

    @Test void testAddition_ExplicitTargetUnit_WithZero() {
        assertEquals(5.0 / 3.0, Length.add(length(5, LengthUnit.FEET),
                length(0, LengthUnit.INCHES), LengthUnit.YARDS).getValue(), EPS);
    }

    @Test void testAddition_ExplicitTargetUnit_NegativeValues() {
        assertEquals(36.0, Length.add(length(5, LengthUnit.FEET),
                length(-2, LengthUnit.FEET), LengthUnit.INCHES).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_NullTargetUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> length(1, LengthUnit.FEET).add(length(12, LengthUnit.INCHES), (LengthUnit) null));
    }

    @Test void testAddition_ExplicitTargetUnit_NullOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> length(1, LengthUnit.FEET).add((Length) null, LengthUnit.YARDS));
    }

    @Test void testAddition_ExplicitTargetUnit_InvalidEnum() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("KILOGRAMS"));
    }

    @Test void testAddition_ExplicitTargetUnit_LargeToSmallScale() {
        assertEquals(18000.0, Length.add(length(1000, LengthUnit.FEET),
                length(500, LengthUnit.FEET), LengthUnit.INCHES).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_SmallToLargeScale() {
        assertEquals(2.0 / 3.0, Length.add(length(12, LengthUnit.INCHES),
                length(12, LengthUnit.INCHES), LengthUnit.YARDS).getValue(), EPS);
    }

    @Test void testAddition_ExplicitTargetUnit_ResultUnitIsSelectedUnit() {
        assertEquals(LengthUnit.CENTIMETERS, Length.add(length(1, LengthUnit.FEET),
                length(12, LengthUnit.INCHES), LengthUnit.CENTIMETERS).getUnit());
    }

    @Test void testAddition_ExplicitTargetUnit_AllUnitCombinations() {
        for (LengthUnit firstUnit : LengthUnit.values()) {
            for (LengthUnit secondUnit : LengthUnit.values()) {
                for (LengthUnit targetUnit : LengthUnit.values()) {
                    double baseTotal = 2 * firstUnit.getConversionFactor()
                            + 3 * secondUnit.getConversionFactor();
                    Length actual = Length.add(length(2, firstUnit),
                            length(3, secondUnit), targetUnit);
                    assertEquals(baseTotal / targetUnit.getConversionFactor(),
                            actual.getValue(), Math.max(EPS, Math.abs(baseTotal) * 1e-9),
                            firstUnit + " + " + secondUnit + " in " + targetUnit);
                }
            }
        }
    }

    @Test void testAddition_ExplicitTargetUnit_PrecisionTolerance() {
        assertEquals(5.08, Length.add(length(2.54, LengthUnit.CENTIMETERS),
                length(1, LengthUnit.INCHES), LengthUnit.CENTIMETERS).getValue(), EPS);
    }

    @Test void testAddition_ExplicitTargetUnit_BackwardCompatibleWithUC6() {
        assertEquals(LengthUnit.FEET, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES)).getUnit());
    }

    @Test void testAddition_ExplicitTargetUnit_DoesNotMutateInputs() {
        Length original = length(1, LengthUnit.FEET);
        original.add(length(12, LengthUnit.INCHES), LengthUnit.YARDS);
        assertEquals(1.0, original.getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_DemoLengthOverload() {
        assertEquals(LengthUnit.YARDS, QuantityMeasurementApp.demonstrateLengthAddition(
                length(1, LengthUnit.FEET),
                length(12, LengthUnit.INCHES), LengthUnit.YARDS).getUnit());
    }

    @Test void testAddition_ExplicitTargetUnit_DemoRawOverload() {
        assertEquals(24.0, QuantityMeasurementApp.demonstrateLengthAddition(
                1, LengthUnit.FEET, 12, LengthUnit.INCHES,
                LengthUnit.INCHES).getValue());
    }

    @Test void testAddition_ExplicitTargetUnit_DemoNullFirstOperand() {
        assertThrows(IllegalArgumentException.class, () ->
                QuantityMeasurementApp.demonstrateLengthAddition(
                        null, length(1, LengthUnit.INCHES), LengthUnit.YARDS));
    }
}
