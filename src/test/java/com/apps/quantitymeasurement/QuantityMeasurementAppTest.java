package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.QuantityMeasurementApp.Feet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityMeasurementAppTest {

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
}
