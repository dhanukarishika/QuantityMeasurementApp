package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.apps.quantitymeasurement.LengthUnit.*;
import static com.apps.quantitymeasurement.WeightUnit.*;
import static com.apps.quantitymeasurement.VolumeUnit.*;

/** UC12 cross-category subtraction and dimensionless division tests. */
class QuantityArithmeticTest {
    private static Quantity<LengthUnit> l(double x, LengthUnit u) { return new Quantity<>(x,u); }
    private static Quantity<WeightUnit> w(double x, WeightUnit u) { return new Quantity<>(x,u); }
    private static Quantity<VolumeUnit> v(double x, VolumeUnit u) { return new Quantity<>(x,u); }

    @SuppressWarnings({"rawtypes","unchecked"})
    private static Quantity raw(Quantity<?> x) { return (Quantity) x; }

    @Test
    void testSubtraction_SameUnit_FeetMinusFeet() {
        assertEquals(5.0,l(10,FEET).subtract(l(5,FEET)).getValue());
    }

    @Test
    void testSubtraction_SameUnit_LitreMinusLitre() {
        assertEquals(7.0,v(10,LITRE).subtract(v(3,LITRE)).getValue());
    }

    @Test
    void testSubtraction_CrossUnit_FeetMinusInches() {
        assertEquals(9.5,l(10,FEET).subtract(l(6,INCHES)).getValue());
    }

    @Test
    void testSubtraction_CrossUnit_InchesMinusFeet() {
        assertEquals(60,l(120,INCHES).subtract(l(5,FEET)).getValue());
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Feet() {
        assertEquals(FEET,l(10,FEET).subtract(l(6,INCHES),FEET).getUnit());
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Inches() {
        assertEquals(114,l(10,FEET).subtract(l(6,INCHES),INCHES).getValue());
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Millilitre() {
        assertEquals(3000,v(5,LITRE).subtract(v(2,LITRE),MILLILITRE).getValue());
    }

    @Test
    void testSubtraction_ResultingInNegative() {
        assertEquals(-5,l(5,FEET).subtract(l(10,FEET)).getValue());
    }

    @Test
    void testSubtraction_ResultingInZero() {
        assertEquals(0,l(10,FEET).subtract(l(120,INCHES)).getValue());
    }

    @Test
    void testSubtraction_WithZeroOperand() {
        assertEquals(5,l(5,FEET).subtract(l(0,INCHES)).getValue());
    }

    @Test
    void testSubtraction_WithNegativeValues() {
        assertEquals(7,l(5,FEET).subtract(l(-2,FEET)).getValue());
    }

    @Test
    void testSubtraction_NonCommutative() {
        assertNotEquals(l(10,FEET).subtract(l(5,FEET)),l(5,FEET).subtract(l(10,FEET)));
    }

    @Test
    void testSubtraction_WithLargeValues() {
        assertEquals(5e5,w(1e6,KILOGRAM).subtract(w(5e5,KILOGRAM)).getValue());
    }

    @Test
    void testSubtraction_TwoDecimalRounding() {
        assertEquals(1.24,l(2,FEET).subtract(l(0.765,FEET)).getValue());
    }

    @Test
    void testSubtraction_SmallValuesFollowSpecifiedRounding() {
        assertEquals(0.0,l(0.001,FEET).subtract(l(0.0005,FEET)).getValue());
    }

    @Test
    void testSubtraction_NullOperand() {
        assertThrows(IllegalArgumentException.class,()->l(10,FEET).subtract((Quantity<LengthUnit>)null));
    }

    @Test
    void testSubtraction_NullTargetUnit() {
        assertThrows(IllegalArgumentException.class,()->l(10,FEET).subtract(l(5,FEET),(LengthUnit)null));
    }

    @Test
    void testSubtraction_CrossCategoryRuntime() {
        assertThrows(IllegalArgumentException.class,()->raw(l(10,FEET)).subtract(raw(w(5,KILOGRAM))));
    }

    @Test
    void testSubtraction_AllMeasurementCategories() {
        assertEquals(3,w(5,KILOGRAM).subtract(w(2,KILOGRAM)).getValue());
    }

    @Test
    void testSubtraction_ChainedOperations() {
        assertEquals(7,l(10,FEET).subtract(l(2,FEET)).subtract(l(1,FEET)).getValue());
    }

    @Test
    void testSubtraction_Immutability() {
        Quantity<LengthUnit> original=l(10,FEET); original.subtract(l(5,FEET));assertEquals(10,original.getValue());
    }

    @Test
    void testSubtraction_ReturnsNewInstance() {
        Quantity<LengthUnit> original=l(10,FEET);assertNotSame(original,original.subtract(l(0,FEET)));
    }

    @Test
    void testSubtraction_ResultUnitExplicit() {
        assertEquals(INCHES,l(2,FEET).subtract(l(6,INCHES),INCHES).getUnit());
    }

    @Test
    void testSubtraction_UnitConversionWeight() {
        assertEquals(5,w(10,KILOGRAM).subtract(w(5000,GRAM)).getValue());
    }

    @Test
    void testSubtraction_UnitConversionVolume() {
        assertEquals(4.5,v(5,LITRE).subtract(v(500,MILLILITRE)).getValue());
    }

    @Test
    void testSubtraction_Overflow() {
        assertThrows(IllegalArgumentException.class,()->l(Double.MAX_VALUE,FEET).subtract(l(-Double.MAX_VALUE,FEET)));
    }

    @Test
    void testDivision_SameUnit_FeetDividedByFeet() {
        assertEquals(5,l(10,FEET).divide(l(2,FEET)));
    }

    @Test
    void testDivision_SameUnit_LitreDividedByLitre() {
        assertEquals(2,v(10,LITRE).divide(v(5,LITRE)));
    }

    @Test
    void testDivision_CrossUnit_FeetDividedByInches() {
        assertEquals(1,l(24,INCHES).divide(l(2,FEET)));
    }

    @Test
    void testDivision_CrossUnit_KilogramDividedByGram() {
        assertEquals(1,w(2,KILOGRAM).divide(w(2000,GRAM)));
    }

    @Test
    void testDivision_RatioGreaterThanOne() {
        assertEquals(5,l(10,FEET).divide(l(2,FEET)));
    }

    @Test
    void testDivision_RatioLessThanOne() {
        assertEquals(0.5,l(5,FEET).divide(l(10,FEET)));
    }

    @Test
    void testDivision_RatioEqualToOne() {
        assertEquals(1,l(10,FEET).divide(l(10,FEET)));
    }

    @Test
    void testDivision_NonCommutative() {
        assertNotEquals(l(10,FEET).divide(l(5,FEET)),l(5,FEET).divide(l(10,FEET)));
    }

    @Test
    void testDivision_ByZero() {
        assertThrows(ArithmeticException.class,()->l(10,FEET).divide(l(0,FEET)));
    }

    @Test
    void testDivision_ByNegativeZero() {
        assertThrows(ArithmeticException.class,()->l(10,FEET).divide(l(-0.0,FEET)));
    }

    @Test
    void testDivision_WithLargeRatio() {
        assertEquals(1e6,w(1e6,KILOGRAM).divide(w(1,KILOGRAM)));
    }

    @Test
    void testDivision_WithSmallRatio() {
        assertEquals(1e-6,w(1,KILOGRAM).divide(w(1e6,KILOGRAM)),1e-12);
    }

    @Test
    void testDivision_NullOperand() {
        assertThrows(IllegalArgumentException.class,()->l(10,FEET).divide(null));
    }

    @Test
    void testDivision_CrossCategoryRuntime() {
        assertThrows(IllegalArgumentException.class,()->raw(l(10,FEET)).divide(raw(w(5,KILOGRAM))));
    }

    @Test
    void testDivision_AllMeasurementCategories() {
        assertEquals(2,v(10,LITRE).divide(v(5,LITRE)));
    }

    @Test
    void testDivision_ZeroNumerator() {
        assertEquals(0,l(0,FEET).divide(l(5,FEET)));
    }

    @Test
    void testDivision_NegativeRatio() {
        assertEquals(-2,l(-10,FEET).divide(l(5,FEET)));
    }

    @Test
    void testDivision_Overflow() {
        assertThrows(ArithmeticException.class,()->l(Double.MAX_VALUE,FEET).divide(l(1e-300,FEET)));
    }

    @Test
    void testDivision_Immutability() {
        Quantity<WeightUnit> original=w(10,KILOGRAM);original.divide(w(2,KILOGRAM));assertEquals(10,original.getValue());
    }

    @Test
    void testDivision_PrecisionHandling() {
        assertEquals(1.0/3.0,l(1,FEET).divide(l(3,FEET)),1e-15);
    }

    @Test
    void testSubtractionAndDivision_Integration() {
        assertEquals(4,l(10,FEET).subtract(l(2,FEET)).divide(l(2,FEET)));
    }

    @Test
    void testSubtractionAddition_Inverse() {
        assertEquals(l(10,FEET),l(10,FEET).add(l(2,FEET)).subtract(l(2,FEET)));
    }

    @Test
    void testDemo_SubtractionImplicit() {
        assertEquals(9.5,QuantityMeasurementApp.demonstrateSubtraction(l(10,FEET),l(6,INCHES)).getValue());
    }

    @Test
    void testDemo_SubtractionExplicit() {
        assertEquals(114,QuantityMeasurementApp.demonstrateSubtraction(l(10,FEET),l(6,INCHES),INCHES).getValue());
    }

    @Test
    void testDemo_Division() {
        assertEquals(2,QuantityMeasurementApp.demonstrateDivision(w(10,KILOGRAM),w(5,KILOGRAM)));
    }

    @Test
    void testDemo_SubtractionVolume() {
        assertEquals(4.5,QuantityMeasurementApp.demonstrateSubtraction(v(5,LITRE),v(500,MILLILITRE)).getValue());
    }

    @Test
    void testSubtraction_ZeroResultUnit() {
        assertEquals(MILLILITRE,v(1,LITRE).subtract(v(1000,MILLILITRE),MILLILITRE).getUnit());
    }

}
