package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** UC9 equality, conversion, addition and cross-category regression tests. */
class WeightTest {
    private static final double EPS = 1e-5;

    private static Weight weight(double value, WeightUnit unit) {
        return new Weight(value, unit);
    }

    @Test void testEquality_KilogramToKilogram_SameValue() {
        assertEquals(weight(1, WeightUnit.KILOGRAM), weight(1, WeightUnit.KILOGRAM));
    }
    @Test void testEquality_KilogramToKilogram_DifferentValue() {
        assertNotEquals(weight(1, WeightUnit.KILOGRAM), weight(2, WeightUnit.KILOGRAM));
    }
    @Test void testEquality_GramToGram_SameValue() {
        assertEquals(weight(200, WeightUnit.GRAM), weight(200, WeightUnit.GRAM));
    }
    @Test void testEquality_PoundToPound_SameValue() {
        assertEquals(weight(2, WeightUnit.POUND), weight(2, WeightUnit.POUND));
    }
    @Test void testEquality_KilogramToGram_EquivalentValue() {
        assertEquals(weight(1, WeightUnit.KILOGRAM), weight(1000, WeightUnit.GRAM));
    }
    @Test void testEquality_GramToKilogram_EquivalentValue() {
        assertEquals(weight(1000, WeightUnit.GRAM), weight(1, WeightUnit.KILOGRAM));
    }
    @Test void testEquality_KilogramToPound_ApproximateValue() {
        assertEquals(weight(1, WeightUnit.KILOGRAM), weight(2.20462, WeightUnit.POUND));
    }
    @Test void testEquality_GramToPound_EquivalentValue() {
        assertEquals(weight(453.592, WeightUnit.GRAM), weight(1, WeightUnit.POUND));
    }
    @Test void testEquality_PoundToGram_EquivalentValue() {
        assertEquals(weight(1, WeightUnit.POUND), weight(453.592, WeightUnit.GRAM));
    }
    @Test void testEquality_WeightVsLength_Incompatible() {
        assertNotEquals(weight(1, WeightUnit.KILOGRAM), new Length(1, LengthUnit.FEET));
    }
    @Test void testEquality_LengthVsWeight_Incompatible() {
        assertNotEquals(new Length(1, LengthUnit.FEET), weight(1, WeightUnit.KILOGRAM));
    }
    @Test void testEquality_NullComparison() {
        assertNotEquals(weight(1, WeightUnit.KILOGRAM), null);
    }
    @Test void testEquality_SameReference() {
        Weight one = weight(1, WeightUnit.KILOGRAM);
        assertEquals(one, one);
    }
    @Test void testEquality_NullUnit_Throws() {
        assertThrows(NullPointerException.class, () -> new Weight(1, null));
    }
    @Test void testEquality_NonFiniteInput_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> weight(Double.NaN, WeightUnit.KILOGRAM));
    }
    @Test void testEquality_TransitiveProperty() {
        Weight a = weight(1, WeightUnit.KILOGRAM);
        Weight b = weight(1000, WeightUnit.GRAM);
        Weight c = weight(2.20462, WeightUnit.POUND);
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c));
    }
    @Test void testEquality_ZeroValue() {
        assertEquals(weight(0, WeightUnit.KILOGRAM), weight(0, WeightUnit.GRAM));
    }
    @Test void testEquality_NegativeWeight() {
        assertEquals(weight(-1, WeightUnit.KILOGRAM), weight(-1000, WeightUnit.GRAM));
    }
    @Test void testEquality_LargeWeightValue() {
        assertEquals(weight(1000, WeightUnit.KILOGRAM), weight(1e6, WeightUnit.GRAM));
    }
    @Test void testEquality_SmallWeightValue() {
        assertEquals(weight(0.001, WeightUnit.KILOGRAM), weight(1, WeightUnit.GRAM));
    }
    @Test void testHashCode_CrossUnitEquality() {
        assertEquals(weight(1, WeightUnit.KILOGRAM).hashCode(),
                weight(2.20462, WeightUnit.POUND).hashCode());
    }
    @Test void testHashSet_EquivalentUnitsDeduplicated() {
        HashSet<Weight> values = new HashSet<>();
        values.add(weight(1, WeightUnit.KILOGRAM));
        values.add(weight(1000, WeightUnit.GRAM));
        assertEquals(1, values.size());
    }
    @Test void testConversion_PoundToKilogram() {
        assertEquals(1.0, weight(2.20462, WeightUnit.POUND)
                .convertTo(WeightUnit.KILOGRAM).getValue(), EPS);
    }
    @Test void testConversion_KilogramToPound() {
        assertEquals(2.20462, weight(1, WeightUnit.KILOGRAM)
                .convertTo(WeightUnit.POUND).getValue(), EPS);
    }
    @Test void testConversion_KilogramToGram() {
        assertEquals(1000.0, weight(1, WeightUnit.KILOGRAM)
                .convertTo(WeightUnit.GRAM).getValue());
    }
    @Test void testConversion_GramToPound() {
        assertEquals(500.0 / 453.592, weight(500, WeightUnit.GRAM)
                .convertTo(WeightUnit.POUND).getValue(), EPS);
    }
    @Test void testConversion_SameUnit() {
        assertEquals(5, weight(5, WeightUnit.KILOGRAM).convertTo(WeightUnit.KILOGRAM).getValue());
    }
    @Test void testConversion_ZeroValue() {
        assertEquals(0, weight(0, WeightUnit.KILOGRAM).convertTo(WeightUnit.GRAM).getValue());
    }
    @Test void testConversion_NegativeValue() {
        assertEquals(-1000, weight(-1, WeightUnit.KILOGRAM).convertTo(WeightUnit.GRAM).getValue());
    }
    @Test void testConversion_RoundTrip() {
        assertEquals(1.5, weight(1.5, WeightUnit.KILOGRAM)
                .convertTo(WeightUnit.POUND).convertTo(WeightUnit.KILOGRAM).getValue(), EPS);
    }
    @Test void testConversion_AllUnitPairsRoundTrip() {
        for (WeightUnit source : WeightUnit.values()) {
            for (WeightUnit target : WeightUnit.values()) {
                assertEquals(2.5, weight(2.5, source).convertTo(target)
                        .convertTo(source).getValue(), EPS, source + " -> " + target);
            }
        }
    }
    @Test void testConversion_NullTarget_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> weight(1, WeightUnit.KILOGRAM).convertTo(null));
    }
    @Test void testConversion_ImmutableOriginal() {
        Weight first = weight(1, WeightUnit.KILOGRAM);
        first.convertTo(WeightUnit.GRAM);
        assertEquals(WeightUnit.KILOGRAM, first.getUnit());
    }
    @Test void testAddition_SameUnit_KilogramPlusKilogram() {
        assertEquals(weight(3, WeightUnit.KILOGRAM),
                weight(1, WeightUnit.KILOGRAM).add(weight(2, WeightUnit.KILOGRAM)));
    }
    @Test void testAddition_CrossUnit_KilogramPlusGram() {
        assertEquals(weight(2, WeightUnit.KILOGRAM),
                weight(1, WeightUnit.KILOGRAM).add(weight(1000, WeightUnit.GRAM)));
    }
    @Test void testAddition_CrossUnit_GramPlusKilogram() {
        assertEquals(weight(1000, WeightUnit.GRAM),
                weight(500, WeightUnit.GRAM).add(weight(0.5, WeightUnit.KILOGRAM)));
    }
    @Test void testAddition_CrossUnit_PoundPlusKilogram() {
        assertEquals(4.40924, weight(2.20462, WeightUnit.POUND)
                .add(weight(1, WeightUnit.KILOGRAM)).getValue(), EPS);
    }
    @Test void testAddition_ExplicitTargetUnit_Gram() {
        assertEquals(weight(2000, WeightUnit.GRAM),
                weight(1, WeightUnit.KILOGRAM).add(weight(1000, WeightUnit.GRAM), WeightUnit.GRAM));
    }
    @Test void testAddition_ExplicitTargetUnit_Pound() {
        assertEquals(2.0, weight(1, WeightUnit.POUND)
                .add(weight(453.592, WeightUnit.GRAM), WeightUnit.POUND).getValue(), EPS);
    }
    @Test void testAddition_ExplicitTargetUnit_Kilogram() {
        assertEquals(3.814368, weight(2, WeightUnit.KILOGRAM)
                .add(weight(4, WeightUnit.POUND), WeightUnit.KILOGRAM).getValue(), EPS);
    }
    @Test void testAddition_Commutativity() {
        Weight a = weight(1, WeightUnit.KILOGRAM);
        Weight b = weight(1000, WeightUnit.GRAM);
        assertEquals(a.add(b), b.add(a));
    }
    @Test void testAddition_ExplicitTarget_Commutativity() {
        Weight a = weight(1, WeightUnit.KILOGRAM);
        Weight b = weight(2, WeightUnit.POUND);
        assertEquals(Weight.add(a, b, WeightUnit.GRAM),
                Weight.add(b, a, WeightUnit.GRAM));
    }
    @Test void testAddition_WithZero() {
        assertEquals(weight(5, WeightUnit.KILOGRAM),
                weight(5, WeightUnit.KILOGRAM).add(weight(0, WeightUnit.GRAM)));
    }
    @Test void testAddition_NegativeValues() {
        assertEquals(weight(3, WeightUnit.KILOGRAM),
                weight(5, WeightUnit.KILOGRAM).add(weight(-2000, WeightUnit.GRAM)));
    }
    @Test void testAddition_LargeValues() {
        assertEquals(weight(2e6, WeightUnit.KILOGRAM),
                weight(1e6, WeightUnit.KILOGRAM).add(weight(1e6, WeightUnit.KILOGRAM)));
    }
    @Test void testAddition_NullOperand_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> weight(1, WeightUnit.GRAM).add((Weight) null));
    }
    @Test void testAddition_NullTarget_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> weight(1, WeightUnit.GRAM).add(weight(2, WeightUnit.GRAM), (WeightUnit) null));
    }
    @Test void testAddition_Overflow_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> weight(Double.MAX_VALUE, WeightUnit.KILOGRAM)
                        .add(weight(Double.MAX_VALUE, WeightUnit.KILOGRAM)));
    }
    @Test void testAddition_NoMutation() {
        Weight original = weight(1, WeightUnit.KILOGRAM);
        original.add(weight(500, WeightUnit.GRAM));
        assertEquals(1.0, original.getValue());
    }
    @Test void testAddition_NewInstance() {
        Weight first = weight(1, WeightUnit.KILOGRAM);
        assertNotSame(first, first.add(weight(0, WeightUnit.GRAM)));
    }
    @Test void testWeightUnit_KilogramFactor() {
        assertEquals(1.0, WeightUnit.KILOGRAM.getConversionFactor());
    }
    @Test void testWeightUnit_GramFactor() {
        assertEquals(0.001, WeightUnit.GRAM.getConversionFactor());
    }
    @Test void testWeightUnit_PoundFactor() {
        assertEquals(0.453592, WeightUnit.POUND.getConversionFactor());
    }
    @Test void testWeightUnit_ConvertToBase() {
        assertEquals(1.0, WeightUnit.GRAM.convertToBaseUnit(1000.0));
    }
    @Test void testWeightUnit_ConvertFromBase() {
        assertEquals(1000.0, WeightUnit.GRAM.convertFromBaseUnit(1.0));
    }
    @Test void testWeightUnit_InvalidEnum() {
        assertThrows(IllegalArgumentException.class, () -> WeightUnit.valueOf("FEET"));
    }
    @Test void testWeightUnit_InvalidConversionInput() {
        assertThrows(IllegalArgumentException.class,
                () -> WeightUnit.POUND.convertToBaseUnit(Double.POSITIVE_INFINITY));
    }
    @Test void testWeight_ToString() {
        assertEquals("Weight{value=1.0, unit=KILOGRAM}", weight(1, WeightUnit.KILOGRAM).toString());
    }
    @Test void testApp_WeightComparison() {
        assertTrue(QuantityMeasurementApp.demonstrateWeightComparison(
                1, WeightUnit.KILOGRAM, 1000, WeightUnit.GRAM));
    }
    @Test void testApp_WeightConversion() {
        assertEquals(1000, QuantityMeasurementApp.demonstrateWeightConversion(
                1, WeightUnit.KILOGRAM, WeightUnit.GRAM).getValue());
    }
    @Test void testApp_WeightAddition() {
        assertEquals(weight(2, WeightUnit.KILOGRAM),
                QuantityMeasurementApp.demonstrateWeightAddition(
                        weight(1, WeightUnit.KILOGRAM), weight(1000, WeightUnit.GRAM)));
    }
}
