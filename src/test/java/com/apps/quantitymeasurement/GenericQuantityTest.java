package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

/** UC10: one generic quantity implementation for length, weight and new categories. */
class GenericQuantityTest {
    private static final double EPS = 1e-5;

    private enum VolumeUnit implements IMeasurable {
        LITER(1.0), MILLILITER(0.001);
        private final double factor;
        VolumeUnit(double factor) { this.factor = factor; }
        public double getConversionFactor() { return factor; }
        public double convertToBaseUnit(double value) { return value * factor; }
        public double convertFromBaseUnit(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    @Test void testIMeasurableInterface_LengthUnitImplementation() {
        assertTrue(IMeasurable.class.isAssignableFrom(LengthUnit.class));
    }

    @Test void testIMeasurableInterface_WeightUnitImplementation() {
        assertTrue(IMeasurable.class.isAssignableFrom(WeightUnit.class));
    }

    @Test void testIMeasurableInterface_GetUnitName() {
        assertEquals("FEET", LengthUnit.FEET.getUnitName());
    }

    @Test void testIMeasurableInterface_WeightName() {
        assertEquals("GRAM", WeightUnit.GRAM.getUnitName());
    }

    @Test void testGenericQuantity_LengthOperations_Equality() {
        assertEquals(new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES));
    }

    @Test void testGenericQuantity_WeightOperations_Equality() {
        assertEquals(new Quantity<>(1.0, WeightUnit.KILOGRAM),
                new Quantity<>(1000.0, WeightUnit.GRAM));
    }

    @Test void testGenericQuantity_ApproximatePoundEquality() {
        assertEquals(new Quantity<>(1.0, WeightUnit.KILOGRAM),
                new Quantity<>(2.20462, WeightUnit.POUND));
    }

    @Test void testGenericQuantity_LengthOperations_Conversion() {
        assertEquals(12.0, new Quantity<>(1.0, LengthUnit.FEET)
                .convertTo(LengthUnit.INCHES).getValue());
    }

    @Test void testGenericQuantity_WeightOperations_Conversion() {
        assertEquals(1000.0, new Quantity<>(1.0, WeightUnit.KILOGRAM)
                .convertTo(WeightUnit.GRAM).getValue());
    }

    @Test void testGenericQuantity_LengthOperations_Addition() {
        assertEquals(new Quantity<>(2.0, LengthUnit.FEET),
                new Quantity<>(1.0, LengthUnit.FEET)
                        .add(new Quantity<>(12.0, LengthUnit.INCHES), LengthUnit.FEET));
    }

    @Test void testGenericQuantity_WeightOperations_Addition() {
        assertEquals(new Quantity<>(2.0, WeightUnit.KILOGRAM),
                new Quantity<>(1.0, WeightUnit.KILOGRAM)
                        .add(new Quantity<>(1000.0, WeightUnit.GRAM), WeightUnit.KILOGRAM));
    }

    @Test void testGenericQuantity_DefaultUnitAddition() {
        assertEquals(LengthUnit.INCHES,
                new Quantity<>(12.0, LengthUnit.INCHES)
                        .add(new Quantity<>(1.0, LengthUnit.FEET)).getUnit());
    }

    @Test void testCrossCategoryPrevention_LengthVsWeight() {
        assertNotEquals(new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(1.0, WeightUnit.KILOGRAM));
    }

    @Test void testCrossCategoryPrevention_WeightVsLength() {
        assertNotEquals(new Quantity<>(1000.0, WeightUnit.GRAM),
                new Quantity<>(1.0, LengthUnit.FEET));
    }

    @Test void testGenericQuantity_ConstructorValidation_NullUnit() {
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(1.0, null));
    }

    @Test void testGenericQuantity_ConstructorValidation_InvalidValue() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(Double.NaN, LengthUnit.FEET));
    }

    @Test void testGenericQuantity_ConstructorValidation_Infinity() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(Double.POSITIVE_INFINITY, WeightUnit.POUND));
    }

    @Test void testGenericQuantity_Conversion_AllLengthUnits() {
        for (LengthUnit source : LengthUnit.values()) {
            for (LengthUnit target : LengthUnit.values()) {
                Quantity<LengthUnit> original = new Quantity<>(2.5, source);
                assertEquals(2.5, original.convertTo(target).convertTo(source).getValue(),
                        EPS, source + " to " + target);
            }
        }
    }

    @Test void testGenericQuantity_Conversion_AllWeightUnits() {
        for (WeightUnit source : WeightUnit.values()) {
            for (WeightUnit target : WeightUnit.values()) {
                Quantity<WeightUnit> original = new Quantity<>(2.5, source);
                assertEquals(2.5, original.convertTo(target).convertTo(source).getValue(),
                        EPS, source + " to " + target);
            }
        }
    }

    @Test void testGenericQuantity_Addition_ExplicitTarget() {
        Quantity<WeightUnit> sum = new Quantity<>(1.0, WeightUnit.KILOGRAM)
                .add(new Quantity<>(1000.0, WeightUnit.GRAM), WeightUnit.GRAM);
        assertEquals(2000.0, sum.getValue());
    }

    @Test void testGenericQuantity_Addition_NullOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(1.0, WeightUnit.KILOGRAM).add((Quantity<WeightUnit>) null));
    }

    @Test void testGenericQuantity_Addition_NullTarget() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(1.0, LengthUnit.FEET)
                        .add(new Quantity<>(12.0, LengthUnit.INCHES), (LengthUnit) null));
    }

    @Test void testGenericQuantity_Conversion_NullTarget() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(1.0, LengthUnit.FEET).convertTo(null));
    }

    @Test void testGenericQuantity_Addition_NoMutation() {
        Quantity<WeightUnit> original = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        original.add(new Quantity<>(1000.0, WeightUnit.GRAM));
        assertEquals(1.0, original.getValue());
    }

    @Test void testGenericQuantity_Conversion_NewInstance() {
        Quantity<LengthUnit> original = new Quantity<>(1.0, LengthUnit.FEET);
        assertNotSame(original, original.convertTo(LengthUnit.FEET));
    }

    @Test void testGenericQuantity_HashCode_Consistency() {
        assertEquals(new Quantity<>(1.0, WeightUnit.KILOGRAM).hashCode(),
                new Quantity<>(1000.0, WeightUnit.GRAM).hashCode());
    }

    @Test void testGenericQuantity_HashSet_Deduplication() {
        HashSet<Quantity<LengthUnit>> set = new HashSet<>();
        set.add(new Quantity<>(1.0, LengthUnit.FEET));
        set.add(new Quantity<>(12.0, LengthUnit.INCHES));
        assertEquals(1, set.size());
    }

    @Test void testGenericQuantity_Equality_Reflexive() {
        Quantity<LengthUnit> q = new Quantity<>(1.0, LengthUnit.FEET);
        assertEquals(q, q);
    }

    @Test void testGenericQuantity_Equality_Transitive() {
        Quantity<WeightUnit> a = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> b = new Quantity<>(1000.0, WeightUnit.GRAM);
        Quantity<WeightUnit> c = new Quantity<>(2.20462, WeightUnit.POUND);
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c));
    }

    @Test void testGenericQuantity_Equality_Null() {
        assertNotEquals(new Quantity<>(1.0, LengthUnit.FEET), null);
    }

    @Test void testQuantityMeasurementApp_SimplifiedDemonstration_Equality() {
        assertTrue(QuantityMeasurementApp.demonstrateEquality(
                new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES)));
    }

    @Test void testQuantityMeasurementApp_SimplifiedDemonstration_WeightEquality() {
        assertTrue(QuantityMeasurementApp.demonstrateEquality(
                new Quantity<>(1.0, WeightUnit.KILOGRAM),
                new Quantity<>(1000.0, WeightUnit.GRAM)));
    }

    @Test void testQuantityMeasurementApp_SimplifiedDemonstration_Conversion() {
        assertEquals(1000.0, QuantityMeasurementApp.demonstrateConversion(
                new Quantity<>(1.0, WeightUnit.KILOGRAM), WeightUnit.GRAM).getValue());
    }

    @Test void testQuantityMeasurementApp_SimplifiedDemonstration_Addition() {
        assertEquals(2.0, QuantityMeasurementApp.demonstrateAddition(
                new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES)).getValue());
    }

    @Test void testQuantityMeasurementApp_SimplifiedDemonstration_ExplicitUnit() {
        assertEquals(24.0, QuantityMeasurementApp.demonstrateAddition(
                new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES),
                LengthUnit.INCHES).getValue());
    }

    @Test void testScalability_NewUnitEnumIntegration() {
        assertEquals(new Quantity<>(1.0, VolumeUnit.LITER),
                new Quantity<>(1000.0, VolumeUnit.MILLILITER));
    }

    @Test void testScalability_NewCategoryAddition() {
        assertEquals(2.0, new Quantity<>(1.0, VolumeUnit.LITER)
                .add(new Quantity<>(1000.0, VolumeUnit.MILLILITER)).getValue());
    }

    @Test void testScalability_NewCategoryConversion() {
        assertEquals(500.0, new Quantity<>(0.5, VolumeUnit.LITER)
                .convertTo(VolumeUnit.MILLILITER).getValue());
    }

    @Test void testScalability_DifferentNewAndExistingCategories() {
        assertNotEquals(new Quantity<>(1.0, VolumeUnit.LITER),
                new Quantity<>(1.0, LengthUnit.FEET));
    }

    @Test void testGenericQuantity_ExplicitUnitCommutativity() {
        Quantity<LengthUnit> a = new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> b = new Quantity<>(12.0, LengthUnit.INCHES);
        assertEquals(a.add(b, LengthUnit.YARDS), b.add(a, LengthUnit.YARDS));
    }

    @Test void testGenericQuantity_ValueObjectToString() {
        assertEquals("Quantity{value=1.0, unit=FEET}",
                new Quantity<>(1.0, LengthUnit.FEET).toString());
    }

    @Test void testGenericQuantity_ImmutableFinalFields() {
        for (java.lang.reflect.Field field : Quantity.class.getDeclaredFields()) {
            if (!field.isSynthetic()) {
                assertTrue(Modifier.isFinal(field.getModifiers()), field.getName());
            }
        }
    }

    @Test void testLegacyLengthApi_StillWorks() {
        assertEquals(new Length(2.0, LengthUnit.FEET),
                new Length(1.0, LengthUnit.FEET).add(new Length(12.0, LengthUnit.INCHES)));
    }

    @Test void testLegacyWeightApi_StillWorks() {
        assertEquals(new Weight(2.0, WeightUnit.KILOGRAM),
                new Weight(1.0, WeightUnit.KILOGRAM).add(new Weight(1000.0, WeightUnit.GRAM)));
    }
}
