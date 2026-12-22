package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.QuantityMeasurementApp.Feet;
import com.apps.quantitymeasurement.QuantityMeasurementApp.Inches;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityMeasurementAppTest {

    // Existing UC1 regression tests
    @Test
    void testEquality_SameValue() {
        assertTrue(new Feet(1.0).equals(new Feet(1.0)), "Equal feet values must compare equal");
    }

    @Test
    void testEquality_DifferentValue() {
        assertFalse(new Feet(1.0).equals(new Feet(2.0)), "Different feet values must not compare equal");
    }

    @Test
    void testEquality_NullComparison() {
        assertFalse(new Feet(1.0).equals(null), "Feet must not be equal to null");
    }

    @Test
    void testEquality_NonNumericInput() {
        assertFalse(new Feet(1.0).equals("1.0"), "Feet must not equal an object of another type");
    }

    @Test
    void testEquality_SameReference() {
        Feet feet = new Feet(1.0);
        assertTrue(feet.equals(feet), "An object must equal itself");
    }

    @Test
    void testEquality_Symmetric() {
        Feet first = new Feet(1.0);
        Feet second = new Feet(1.0);
        assertEquals(first.equals(second), second.equals(first), "Equality must be symmetric");
    }

    @Test
    void testEquality_Transitive() {
        Feet first = new Feet(1.0);
        Feet second = new Feet(1.0);
        Feet third = new Feet(1.0);
        assertTrue(first.equals(second) && second.equals(third) && first.equals(third),
                "Equality must be transitive");
    }

    @Test
    void testEquality_Consistent() {
        Feet first = new Feet(1.0);
        Feet second = new Feet(1.0);
        boolean initial = first.equals(second);
        assertEquals(initial, first.equals(second), "Equality must be consistent between calls");
    }

    @Test
    void testEquality_HashCodeConsistentWithEquals() {
        assertEquals(new Feet(1.0).hashCode(), new Feet(1.0).hashCode(),
                "Equal feet objects must share a hash code");
    }

    @Test
    void testEquality_PositiveAndNegativeZeroAreDifferent() {
        assertFalse(new Feet(0.0).equals(new Feet(-0.0)),
                "Double.compare distinguishes positive and negative zero");
    }

    // UC2 inches equality tests
    @Test
    void testInchesEquality_SameValue() {
        assertTrue(new Inches(1.0).equals(new Inches(1.0)), "Equal inch values must compare equal");
    }

    @Test
    void testInchesEquality_DifferentValue() {
        assertFalse(new Inches(1.0).equals(new Inches(2.0)), "Different inch values must not compare equal");
    }

    @Test
    void testInchesEquality_NullComparison() {
        assertFalse(new Inches(1.0).equals(null), "Inches must not be equal to null");
    }

    @Test
    void testInchesEquality_NonNumericInput() {
        assertFalse(new Inches(1.0).equals("1.0"), "Inches must not equal an object of another type");
    }

    @Test
    void testInchesEquality_SameReference() {
        Inches inches = new Inches(1.0);
        assertTrue(inches.equals(inches), "An inch measurement must equal itself");
    }

    @Test
    void testInchesEquality_Symmetric() {
        Inches first = new Inches(1.0);
        Inches second = new Inches(1.0);
        assertEquals(first.equals(second), second.equals(first), "Inches equality must be symmetric");
    }

    @Test
    void testInchesEquality_Transitive() {
        Inches first = new Inches(1.0);
        Inches second = new Inches(1.0);
        Inches third = new Inches(1.0);
        assertTrue(first.equals(second) && second.equals(third) && first.equals(third),
                "Inches equality must be transitive");
    }

    @Test
    void testInchesEquality_Consistent() {
        Inches first = new Inches(1.0);
        Inches second = new Inches(1.0);
        boolean initial = first.equals(second);
        assertEquals(initial, first.equals(second), "Inches equality must be consistent");
    }

    @Test
    void testInchesEquality_HashCodeConsistentWithEquals() {
        assertEquals(new Inches(1.0).hashCode(), new Inches(1.0).hashCode(),
                "Equal inch measurements must share a hash code");
    }

    @Test
    void testInchesEquality_PositiveAndNegativeZeroAreDifferent() {
        assertFalse(new Inches(0.0).equals(new Inches(-0.0)),
                "Double.compare distinguishes positive and negative zero");
    }

    @Test
    void testInchesEquality_DifferentUnitIsNotEqual() {
        assertFalse(new Inches(12.0).equals(new Feet(1.0)),
                "UC2 does not compare inches against feet");
    }

    @Test
    void testFeetEquality_DifferentUnitIsNotEqual() {
        assertFalse(new Feet(1.0).equals(new Inches(12.0)),
                "UC2 does not compare feet against inches");
    }
}
