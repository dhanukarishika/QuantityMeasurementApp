package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LengthTest {
    @Test
    void testEquality_FeetToFeet_SameValue() {
        assertEquals(new Length(1.0, LengthUnit.FEET), new Length(1.0, LengthUnit.FEET));
    }

    @Test
    void testEquality_InchToInch_SameValue() {
        assertEquals(new Length(1.0, LengthUnit.INCHES), new Length(1.0, LengthUnit.INCHES));
    }

    @Test
    void testEquality_FeetToInches_EquivalentValue() {
        assertEquals(new Length(1.0, LengthUnit.FEET), new Length(12.0, LengthUnit.INCHES));
    }

    @Test
    void testEquality_InchesToFeet_EquivalentValue() {
        assertEquals(new Length(12.0, LengthUnit.INCHES), new Length(1.0, LengthUnit.FEET));
    }

    @Test
    void testEquality_FeetToFeet_DifferentValue() {
        assertNotEquals(new Length(1.0, LengthUnit.FEET), new Length(2.0, LengthUnit.FEET));
    }

    @Test
    void testEquality_InchToInch_DifferentValue() {
        assertNotEquals(new Length(1.0, LengthUnit.INCHES), new Length(2.0, LengthUnit.INCHES));
    }

    @Test
    void testEquality_CrossUnit_DifferentValue() {
        assertNotEquals(new Length(1.0, LengthUnit.FEET), new Length(11.0, LengthUnit.INCHES));
    }

    @Test
    void testEquality_InvalidUnit() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("METERS"));
    }

    @Test
    void testEquality_NullUnit() {
        assertThrows(NullPointerException.class, () -> new Length(1.0, null));
    }

    @Test
    void testEquality_NaNInput() {
        assertThrows(IllegalArgumentException.class, () -> new Length(Double.NaN, LengthUnit.FEET));
    }

    @Test
    void testEquality_InfiniteInput() {
        assertThrows(IllegalArgumentException.class, () -> new Length(Double.POSITIVE_INFINITY, LengthUnit.INCHES));
    }

    @Test
    void testEquality_SameReference() {
        Length length = new Length(1.0, LengthUnit.FEET);
        assertEquals(length, length);
    }

    @Test
    void testEquality_NullComparison() {
        assertNotEquals(new Length(1.0, LengthUnit.FEET), null);
    }

    @Test
    void testEquality_DifferentClass() {
        assertNotEquals(new Length(1.0, LengthUnit.FEET), "12 inches");
    }

    @Test
    void testEquality_Symmetric() {
        Length feet = new Length(1.0, LengthUnit.FEET);
        Length inches = new Length(12.0, LengthUnit.INCHES);
        assertEquals(feet.equals(inches), inches.equals(feet));
    }

    @Test
    void testEquality_Transitive() {
        Length a = new Length(1.0, LengthUnit.FEET);
        Length b = new Length(12.0, LengthUnit.INCHES);
        Length c = new Length(1.0, LengthUnit.FEET);
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c));
    }

    @Test
    void testEquality_Consistent() {
        Length a = new Length(1.0, LengthUnit.FEET);
        Length b = new Length(12.0, LengthUnit.INCHES);
        boolean initial = a.equals(b);
        assertEquals(initial, a.equals(b));
    }

    @Test
    void testEquality_EquivalentHashCodes() {
        assertEquals(new Length(1.0, LengthUnit.FEET).hashCode(),
                new Length(12.0, LengthUnit.INCHES).hashCode());
    }

    @Test
    void testLengthUnit_ConversionFactors() {
        assertEquals(12.0, LengthUnit.FEET.getConversionFactor());
    }

    @Test
    void testLengthUnit_InchesConversionFactor() {
        assertEquals(1.0, LengthUnit.INCHES.getConversionFactor());
    }

    @Test
    void testLength_GetValue() {
        assertEquals(2.5, new Length(2.5, LengthUnit.FEET).getValue());
    }

    @Test
    void testLength_GetUnit() {
        assertEquals(LengthUnit.INCHES, new Length(2.5, LengthUnit.INCHES).getUnit());
    }

    @Test
    void testEquality_PositiveNegativeZero() {
        assertNotEquals(new Length(0.0, LengthUnit.FEET), new Length(-0.0, LengthUnit.FEET));
    }

    @Test
    void testEquality_CompareUsingAppMethod() {
        assertTrue(QuantityMeasurementApp.demonstrateLengthEquality(
                new Length(1.0, LengthUnit.FEET), new Length(12.0, LengthUnit.INCHES)));
    }
}
