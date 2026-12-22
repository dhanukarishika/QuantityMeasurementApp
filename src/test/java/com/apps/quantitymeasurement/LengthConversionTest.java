package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC5: value conversions, round trips, validation and immutable API. */
class LengthConversionTest {
    private static final double EPSILON = 1.0e-6;

    @Test void testConversion_FeetToInches() {
        assertEquals(12.0, Length.convert(1.0, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_InchesToFeet() {
        assertEquals(2.0, Length.convert(24.0, LengthUnit.INCHES, LengthUnit.FEET));
    }

    @Test void testConversion_YardsToInches() {
        assertEquals(36.0, Length.convert(1.0, LengthUnit.YARDS, LengthUnit.INCHES));
    }

    @Test void testConversion_InchesToYards() {
        assertEquals(2.0, Length.convert(72.0, LengthUnit.INCHES, LengthUnit.YARDS));
    }

    @Test void testConversion_YardsToFeet() {
        assertEquals(9.0, Length.convert(3.0, LengthUnit.YARDS, LengthUnit.FEET));
    }

    @Test void testConversion_FeetToYards() {
        assertEquals(2.0, Length.convert(6.0, LengthUnit.FEET, LengthUnit.YARDS));
    }

    @Test void testConversion_CentimetersToInches() {
        assertEquals(1.0, Length.convert(2.54, LengthUnit.CENTIMETERS, LengthUnit.INCHES), EPSILON);
    }

    @Test void testConversion_CentimetersToFeet() {
        assertEquals(0.393701 / 12.0,
                Length.convert(1.0, LengthUnit.CENTIMETERS, LengthUnit.FEET), EPSILON);
    }

    @Test void testConversion_InchesToCentimeters() {
        assertEquals(1.0 / 0.393701,
                Length.convert(1.0, LengthUnit.INCHES, LengthUnit.CENTIMETERS), EPSILON);
    }

    @Test void testConversion_YardsToCentimeters() {
        assertEquals(36.0 / 0.393701,
                Length.convert(1.0, LengthUnit.YARDS, LengthUnit.CENTIMETERS), EPSILON);
    }

    @Test void testConversion_SameUnit() {
        assertEquals(5.0, Length.convert(5.0, LengthUnit.FEET, LengthUnit.FEET));
    }

    @Test void testConversion_ZeroValue() {
        assertEquals(0.0, Length.convert(0.0, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_NegativeValue() {
        assertEquals(-12.0, Length.convert(-1.0, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_LargeValue() {
        assertEquals(1.2e13, Length.convert(1.0e12, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_SmallValue() {
        assertEquals(1.2e-11, Length.convert(1.0e-12, LengthUnit.FEET, LengthUnit.INCHES), 1e-20);
    }

    @Test void testConversion_RoundTrip_PreservesValue() {
        double converted = Length.convert(3.75, LengthUnit.YARDS, LengthUnit.CENTIMETERS);
        assertEquals(3.75, Length.convert(converted, LengthUnit.CENTIMETERS, LengthUnit.YARDS), EPSILON);
    }

    @Test void testConversion_MultipleStepRoundTrip() {
        double inches = Length.convert(7.0, LengthUnit.FEET, LengthUnit.INCHES);
        double centimeters = Length.convert(inches, LengthUnit.INCHES, LengthUnit.CENTIMETERS);
        assertEquals(7.0, Length.convert(centimeters, LengthUnit.CENTIMETERS, LengthUnit.FEET), EPSILON);
    }

    @Test void testConversion_NullSourceUnit_Throws() {
        assertThrows(IllegalArgumentException.class, () -> Length.convert(1.0, null, LengthUnit.FEET));
    }

    @Test void testConversion_NullTargetUnit_Throws() {
        assertThrows(IllegalArgumentException.class, () -> Length.convert(1.0, LengthUnit.FEET, null));
    }

    @Test void testConversion_NaNValue_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.convert(Double.NaN, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_PositiveInfinity_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.convert(Double.POSITIVE_INFINITY, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_NegativeInfinity_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.convert(Double.NEGATIVE_INFINITY, LengthUnit.FEET, LengthUnit.INCHES));
    }

    @Test void testConversion_Overflow_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.convert(Double.MAX_VALUE, LengthUnit.YARDS, LengthUnit.INCHES));
    }

    @Test void testConversion_UnsupportedEnum_Throws() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("METERS"));
    }

    @Test void testConversion_InstanceReturnsNewObject() {
        Length original = new Length(1.0, LengthUnit.FEET);
        assertNotSame(original, original.convertTo(LengthUnit.INCHES));
    }

    @Test void testConversion_InstanceValue() {
        assertEquals(36.0, new Length(1.0, LengthUnit.YARDS).convertTo(LengthUnit.INCHES).getValue());
    }

    @Test void testConversion_InstanceTargetUnit() {
        assertEquals(LengthUnit.FEET, new Length(24.0, LengthUnit.INCHES).convertTo(LengthUnit.FEET).getUnit());
    }

    @Test void testConversion_InstanceOriginalUnchanged() {
        Length original = new Length(1.0, LengthUnit.YARDS);
        original.convertTo(LengthUnit.FEET);
        assertEquals(LengthUnit.YARDS, original.getUnit());
    }

    @Test void testConversion_InstanceNullTarget_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Length(1.0, LengthUnit.FEET).convertTo(null));
    }

    @Test void testConversion_LengthToString() {
        assertEquals("Length{value=1.0, unit=FEET}", new Length(1.0, LengthUnit.FEET).toString());
    }

    @Test void testConversion_DemoOverloadRawValues() {
        assertEquals(36.0, QuantityMeasurementApp.demonstrateLengthConversion(
                3.0, LengthUnit.FEET, LengthUnit.INCHES).getValue());
    }

    @Test void testConversion_DemoOverloadExistingLength() {
        assertEquals(36.0, QuantityMeasurementApp.demonstrateLengthConversion(
                new Length(1.0, LengthUnit.YARDS), LengthUnit.INCHES).getValue());
    }

    @Test void testConversion_DemoOverloadRejectsNullLength() {
        assertThrows(NullPointerException.class,
                () -> QuantityMeasurementApp.demonstrateLengthConversion(null, LengthUnit.FEET));
    }

    @Test void testConversion_ConversionFactorMaintained() {
        assertEquals(0.393701, LengthUnit.CENTIMETERS.getConversionFactor());
    }

    @Test void testConversion_EqualityRegression() {
        assertEquals(new Length(1.0, LengthUnit.YARDS), new Length(36.0, LengthUnit.INCHES));
    }
}
