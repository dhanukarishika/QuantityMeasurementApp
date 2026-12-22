package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** UC8: standalone, feet-based conversion enum and behavior preservation. */
class StandaloneLengthUnitTest {
    private static final double EPS = 1e-5;

    @Test void testLengthUnitEnum_FeetConstant() {
        assertEquals(1.0, LengthUnit.FEET.getConversionFactor());
    }
    @Test void testLengthUnitEnum_InchesConstant() {
        assertEquals(1.0 / 12.0, LengthUnit.INCHES.getConversionFactor());
    }
    @Test void testLengthUnitEnum_YardsConstant() {
        assertEquals(3.0, LengthUnit.YARDS.getConversionFactor());
    }
    @Test void testLengthUnitEnum_CentimetersConstant() {
        assertEquals(0.393701 / 12.0, LengthUnit.CENTIMETERS.getConversionFactor());
    }
    @Test void testConvertToBaseUnit_FeetToFeet() {
        assertEquals(5.0, LengthUnit.FEET.convertToBaseUnit(5.0));
    }
    @Test void testConvertToBaseUnit_InchesToFeet() {
        assertEquals(1.0, LengthUnit.INCHES.convertToBaseUnit(12.0));
    }
    @Test void testConvertToBaseUnit_YardsToFeet() {
        assertEquals(3.0, LengthUnit.YARDS.convertToBaseUnit(1.0));
    }
    @Test void testConvertToBaseUnit_CentimetersToFeet() {
        assertEquals(1.0, LengthUnit.CENTIMETERS.convertToBaseUnit(30.48), EPS);
    }
    @Test void testConvertFromBaseUnit_FeetToFeet() {
        assertEquals(2.0, LengthUnit.FEET.convertFromBaseUnit(2.0));
    }
    @Test void testConvertFromBaseUnit_FeetToInches() {
        assertEquals(12.0, LengthUnit.INCHES.convertFromBaseUnit(1.0));
    }
    @Test void testConvertFromBaseUnit_FeetToYards() {
        assertEquals(1.0, LengthUnit.YARDS.convertFromBaseUnit(3.0));
    }
    @Test void testConvertFromBaseUnit_FeetToCentimeters() {
        // UC4 specifies an approximate cm-to-inch factor, so 30.48 cm is approximate.
        assertEquals(30.48, LengthUnit.CENTIMETERS.convertFromBaseUnit(1.0), 2e-5);
    }
    @Test void testQuantityLengthRefactored_Equality() {
        assertEquals(new Length(1.0, LengthUnit.FEET), new Length(12.0, LengthUnit.INCHES));
    }
    @Test void testQuantityLengthRefactored_ConvertTo() {
        assertEquals(12.0, new Length(1.0, LengthUnit.FEET).convertTo(LengthUnit.INCHES).getValue());
    }
    @Test void testQuantityLengthRefactored_Add() {
        assertEquals(2.0, new Length(1.0, LengthUnit.FEET)
                .add(new Length(12.0, LengthUnit.INCHES)).getValue());
    }
    @Test void testQuantityLengthRefactored_AddWithTargetUnit() {
        assertEquals(2.0 / 3.0, new Length(1.0, LengthUnit.FEET)
                .add(new Length(12.0, LengthUnit.INCHES), LengthUnit.YARDS).getValue(), EPS);
    }
    @Test void testQuantityLengthRefactored_NullUnit() {
        assertThrows(NullPointerException.class, () -> new Length(1.0, null));
    }
    @Test void testQuantityLengthRefactored_InvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> new Length(Double.NaN, LengthUnit.FEET));
    }
    @Test void testRoundTripConversion_RefactoredDesign() {
        double inches = Length.convert(7.5, LengthUnit.YARDS, LengthUnit.INCHES);
        assertEquals(7.5, Length.convert(inches, LengthUnit.INCHES, LengthUnit.YARDS), EPS);
    }
    @Test void testUnitImmutability() {
        assertEquals(LengthUnit.FEET, LengthUnit.valueOf("FEET"));
    }
    @Test void testStandaloneEnumClass() {
        assertTrue(LengthUnit.class.isEnum());
    }
    @Test void testEnumContainsNoQuantityReference() {
        for (java.lang.reflect.Field field : LengthUnit.class.getDeclaredFields()) {
            assertNotEquals(Length.class, field.getType());
        }
    }
    @Test void testInvalidBaseValue() {
        assertThrows(IllegalArgumentException.class, () ->
                LengthUnit.FEET.convertToBaseUnit(Double.POSITIVE_INFINITY));
    }
    @Test void testInvalidFromBaseValue() {
        assertThrows(IllegalArgumentException.class, () ->
                LengthUnit.INCHES.convertFromBaseUnit(Double.NaN));
    }
    @Test void testAddition_ExplicitUnitNeverMutatesOperands() {
        Length original = new Length(1.0, LengthUnit.FEET);
        original.add(new Length(12.0, LengthUnit.INCHES), LengthUnit.YARDS);
        assertEquals(1.0, original.getValue());
    }
    @Test void testCentimeterEqualsInchesWithApproximation() {
        assertEquals(new Length(100.0, LengthUnit.CENTIMETERS),
                new Length(39.3701, LengthUnit.INCHES));
    }
    @Test void testInvalidUnitName() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("KILOGRAMS"));
    }
}
