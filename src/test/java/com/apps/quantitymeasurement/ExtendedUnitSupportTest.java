package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC4 regression and extended unit tests. */
class ExtendedUnitSupportTest {

    private Length length(double value, LengthUnit unit) {
        return new Length(value, unit);
    }

    @Test void testEquality_YardToYard_SameValue() {
        assertEquals(length(2.0, LengthUnit.YARDS), length(2.0, LengthUnit.YARDS));
    }

    @Test void testEquality_YardToYard_DifferentValue() {
        assertNotEquals(length(1.0, LengthUnit.YARDS), length(2.0, LengthUnit.YARDS));
    }

    @Test void testEquality_YardToFeet_EquivalentValue() {
        assertEquals(length(1.0, LengthUnit.YARDS), length(3.0, LengthUnit.FEET));
    }

    @Test void testEquality_FeetToYard_EquivalentValue() {
        assertEquals(length(3.0, LengthUnit.FEET), length(1.0, LengthUnit.YARDS));
    }

    @Test void testEquality_YardToInches_EquivalentValue() {
        assertEquals(length(1.0, LengthUnit.YARDS), length(36.0, LengthUnit.INCHES));
    }

    @Test void testEquality_InchesToYard_EquivalentValue() {
        assertEquals(length(36.0, LengthUnit.INCHES), length(1.0, LengthUnit.YARDS));
    }

    @Test void testEquality_YardToFeet_NonEquivalentValue() {
        assertNotEquals(length(1.0, LengthUnit.YARDS), length(2.0, LengthUnit.FEET));
    }

    @Test void testEquality_CentimetersToCentimeters_SameValue() {
        assertEquals(length(2.0, LengthUnit.CENTIMETERS), length(2.0, LengthUnit.CENTIMETERS));
    }

    @Test void testEquality_CentimetersToCentimeters_DifferentValue() {
        assertNotEquals(length(1.0, LengthUnit.CENTIMETERS), length(2.0, LengthUnit.CENTIMETERS));
    }

    @Test void testEquality_CentimetersToInches_EquivalentValue() {
        assertEquals(length(1.0, LengthUnit.CENTIMETERS), length(0.393701, LengthUnit.INCHES));
    }

    @Test void testEquality_InchesToCentimeters_EquivalentValue() {
        assertEquals(length(0.393701, LengthUnit.INCHES), length(1.0, LengthUnit.CENTIMETERS));
    }

    @Test void testEquality_HundredCentimetersToInches_EquivalentValue() {
        assertEquals(length(100.0, LengthUnit.CENTIMETERS), length(39.3701, LengthUnit.INCHES));
    }

    @Test void testEquality_CentimetersToFeet_NonEquivalentValue() {
        assertNotEquals(length(1.0, LengthUnit.CENTIMETERS), length(1.0, LengthUnit.FEET));
    }

    @Test void testEquality_CentimetersToYards_NonEquivalentValue() {
        assertNotEquals(length(1.0, LengthUnit.CENTIMETERS), length(1.0, LengthUnit.YARDS));
    }

    @Test void testEquality_YardsToCentimeters_NonEquivalentValue() {
        assertNotEquals(length(1.0, LengthUnit.YARDS), length(1.0, LengthUnit.CENTIMETERS));
    }

    @Test void testEquality_MultiUnit_TransitiveProperty() {
        Length yard = length(1.0, LengthUnit.YARDS);
        Length feet = length(3.0, LengthUnit.FEET);
        Length inches = length(36.0, LengthUnit.INCHES);
        assertTrue(yard.equals(feet) && feet.equals(inches) && yard.equals(inches));
    }

    @Test void testEquality_YardWithNullUnit() {
        assertThrows(NullPointerException.class, () -> new Length(1.0, null));
    }

    @Test void testEquality_YardSameReference() {
        Length yard = length(1.0, LengthUnit.YARDS);
        assertEquals(yard, yard);
    }

    @Test void testEquality_YardNullComparison() {
        assertNotEquals(length(1.0, LengthUnit.YARDS), null);
    }

    @Test void testEquality_CentimetersWithNullUnit() {
        assertThrows(NullPointerException.class, () -> new Length(2.0, null));
    }

    @Test void testEquality_CentimetersSameReference() {
        Length centimeters = length(1.0, LengthUnit.CENTIMETERS);
        assertEquals(centimeters, centimeters);
    }

    @Test void testEquality_CentimetersNullComparison() {
        assertNotEquals(length(1.0, LengthUnit.CENTIMETERS), null);
    }

    @Test void testEquality_AllUnits_ComplexScenario() {
        assertEquals(length(2.0, LengthUnit.YARDS), length(72.0, LengthUnit.INCHES));
    }

    @Test void testEquality_EquivalentUnits_HashCode() {
        assertEquals(length(1.0, LengthUnit.YARDS).hashCode(),
                length(36.0, LengthUnit.INCHES).hashCode());
    }

    @Test void testEquality_CentimetersAndInches_HashCode() {
        assertEquals(length(1.0, LengthUnit.CENTIMETERS).hashCode(),
                length(0.393701, LengthUnit.INCHES).hashCode());
    }

    @Test void testLengthUnit_YardConversionFactor() {
        assertEquals(36.0, LengthUnit.YARDS.getConversionFactor());
    }

    @Test void testLengthUnit_CentimeterConversionFactor() {
        assertEquals(0.393701, LengthUnit.CENTIMETERS.getConversionFactor());
    }

    @Test void testLengthUnit_UnsupportedUnit() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("METERS"));
    }

    @Test void testEquality_InvalidCentimeterValue() {
        assertThrows(IllegalArgumentException.class,
                () -> new Length(Double.NaN, LengthUnit.CENTIMETERS));
    }

    @Test void testEquality_ApplicationComparisonMethod() {
        assertTrue(QuantityMeasurementApp.demonstrateLengthComparison(
                1.0, LengthUnit.YARDS, 3.0, LengthUnit.FEET));
    }
}
