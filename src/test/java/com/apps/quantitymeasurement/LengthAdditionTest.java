package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.Length.LengthUnit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests for UC6: addition of compatible length values. */
class LengthAdditionTest {
    private static final double EPSILON = 1e-6;

    private static Length measure(double value, LengthUnit unit) {
        return new Length(value, unit);
    }

    @Test void testAddition_SameUnit_FeetPlusFeet() {
        assertEquals(measure(3, LengthUnit.FEET),
                measure(1, LengthUnit.FEET).add(measure(2, LengthUnit.FEET)));
    }

    @Test void testAddition_SameUnit_InchPlusInch() {
        assertEquals(measure(12, LengthUnit.INCHES),
                measure(6, LengthUnit.INCHES).add(measure(6, LengthUnit.INCHES)));
    }

    @Test void testAddition_CrossUnit_FeetPlusInches() {
        assertEquals(measure(2, LengthUnit.FEET),
                measure(1, LengthUnit.FEET).add(measure(12, LengthUnit.INCHES)));
    }

    @Test void testAddition_CrossUnit_InchPlusFeet() {
        assertEquals(measure(24, LengthUnit.INCHES),
                measure(12, LengthUnit.INCHES).add(measure(1, LengthUnit.FEET)));
    }

    @Test void testAddition_CrossUnit_YardPlusFeet() {
        assertEquals(measure(2, LengthUnit.YARDS),
                measure(1, LengthUnit.YARDS).add(measure(3, LengthUnit.FEET)));
    }

    @Test void testAddition_CrossUnit_InchesPlusYard() {
        assertEquals(measure(72, LengthUnit.INCHES),
                measure(36, LengthUnit.INCHES).add(measure(1, LengthUnit.YARDS)));
    }

    @Test void testAddition_CrossUnit_CentimeterPlusInch() {
        Length sum = measure(2.54, LengthUnit.CENTIMETERS).add(measure(1, LengthUnit.INCHES));
        assertEquals(5.08, sum.getValue(), EPSILON);
    }

    @Test void testAddition_Commutativity() {
        Length a = measure(1, LengthUnit.FEET);
        Length b = measure(12, LengthUnit.INCHES);
        assertEquals(a.add(b), b.add(a));
    }

    @Test void testAddition_ExplicitTarget_Commutativity() {
        Length a = measure(1, LengthUnit.YARDS);
        Length b = measure(3, LengthUnit.FEET);
        assertEquals(Length.add(a,b,LengthUnit.INCHES),
                Length.add(b,a,LengthUnit.INCHES));
    }

    @Test void testAddition_WithZero() {
        assertEquals(measure(5, LengthUnit.FEET),
                measure(5, LengthUnit.FEET).add(measure(0, LengthUnit.INCHES)));
    }

    @Test void testAddition_NegativeValues() {
        assertEquals(measure(3, LengthUnit.FEET),
                measure(5, LengthUnit.FEET).add(measure(-2, LengthUnit.FEET)));
    }

    @Test void testAddition_NullSecondOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> measure(1, LengthUnit.FEET).add(null));
    }

    @Test void testAddition_NullFirstOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.add(null, measure(1, LengthUnit.FEET)));
    }

    @Test void testAddition_NullTargetUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.add(measure(1, LengthUnit.FEET),
                                 measure(12, LengthUnit.INCHES), null));
    }

    @Test void testAddition_LargeValues() {
        assertEquals(2e6, measure(1e6, LengthUnit.FEET)
                .add(measure(1e6, LengthUnit.FEET)).getValue());
    }

    @Test void testAddition_SmallValues() {
        assertEquals(0.003, measure(0.001, LengthUnit.FEET)
                .add(measure(0.002, LengthUnit.FEET)).getValue(), EPSILON);
    }

    @Test void testAddition_ResultUnitFirstOperand() {
        assertEquals(LengthUnit.YARDS, measure(1, LengthUnit.YARDS)
                .add(measure(3, LengthUnit.FEET)).getUnit());
    }

    @Test void testAddition_ResultIsNewObject() {
        Length a = measure(1, LengthUnit.FEET);
        assertNotSame(a, a.add(measure(0, LengthUnit.INCHES)));
    }

    @Test void testAddition_OriginalObjectsUnchanged() {
        Length a = measure(1, LengthUnit.FEET);
        Length b = measure(12, LengthUnit.INCHES);
        a.add(b);
        assertEquals(12, b.getValue());
    }

    @Test void testAddition_ExplicitTargetUnit() {
        assertEquals(measure(24, LengthUnit.INCHES),
                Length.add(measure(1, LengthUnit.FEET),
                           measure(12, LengthUnit.INCHES), LengthUnit.INCHES));
    }

    @Test void testAddition_RawValueOverload() {
        assertEquals(measure(2, LengthUnit.FEET),
                Length.add(1, LengthUnit.FEET, 12, LengthUnit.INCHES, LengthUnit.FEET));
    }

    @Test void testAddition_NonFiniteRawInput() {
        assertThrows(IllegalArgumentException.class,
                () -> Length.add(Double.NaN, LengthUnit.FEET,
                                 1, LengthUnit.FEET, LengthUnit.FEET));
    }

    @Test void testAddition_RawNullUnit() {
        assertThrows(NullPointerException.class,
                () -> Length.add(1, null, 1, LengthUnit.FEET, LengthUnit.FEET));
    }

    @Test void testAddition_OverflowThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> measure(1e308, LengthUnit.INCHES)
                        .add(measure(1e308, LengthUnit.INCHES)));
    }

    @Test void testAddition_DemoObjectOverload() {
        assertEquals(measure(2, LengthUnit.FEET),
                QuantityMeasurementApp.demonstrateLengthAddition(
                        measure(1, LengthUnit.FEET), measure(12, LengthUnit.INCHES)));
    }

    @Test void testAddition_DemoRawOverload() {
        assertEquals(measure(2, LengthUnit.YARDS),
                QuantityMeasurementApp.demonstrateLengthAddition(
                        1, LengthUnit.YARDS, 3, LengthUnit.FEET));
    }

    @Test void testAddition_DemoNullFirstThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> QuantityMeasurementApp.demonstrateLengthAddition(
                        null, measure(1, LengthUnit.FEET)));
    }
}
