package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.apps.quantitymeasurement.VolumeUnit.*;

/** UC11 regression tests: volume is a third independent Quantity category. */
class VolumeMeasurementTest {
    private static final double EPS = 1e-5;

    private static Quantity<VolumeUnit> q(double value, VolumeUnit unit) {
        return new Quantity<>(value, unit);
    }

    @Test
    void testEquality_LitreToLitre_SameValue() {
        assertEquals(q(1,LITRE),q(1,LITRE));
    }

    @Test
    void testEquality_LitreToLitre_DifferentValue() {
        assertNotEquals(q(1,LITRE),q(2,LITRE));
    }

    @Test
    void testEquality_MillilitreToMillilitre_SameValue() {
        assertEquals(q(100,MILLILITRE),q(100,MILLILITRE));
    }

    @Test
    void testEquality_GallonToGallon_SameValue() {
        assertEquals(q(2,GALLON),q(2,GALLON));
    }

    @Test
    void testEquality_LitreToMillilitre_EquivalentValue() {
        assertEquals(q(1,LITRE),q(1000,MILLILITRE));
    }

    @Test
    void testEquality_MillilitreToLitre_EquivalentValue() {
        assertEquals(q(1000,MILLILITRE),q(1,LITRE));
    }

    @Test
    void testEquality_LitreToGallon_ApproximateValue() {
        assertEquals(q(1,LITRE),q(0.264172,GALLON));
    }

    @Test
    void testEquality_GallonToLitre_EquivalentValue() {
        assertEquals(q(1,GALLON),q(3.78541,LITRE));
    }

    @Test
    void testEquality_GallonToMillilitre_EquivalentValue() {
        assertEquals(q(1,GALLON),q(3785.41,MILLILITRE));
    }

    @Test
    void testEquality_VolumeVsLength_Incompatible() {
        assertNotEquals(q(1,LITRE),new Quantity<>(1,LengthUnit.FEET));
    }

    @Test
    void testEquality_VolumeVsWeight_Incompatible() {
        assertNotEquals(q(1,LITRE),new Quantity<>(1,WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_NullComparison() {
        assertNotEquals(q(1,LITRE),null);
    }

    @Test
    void testEquality_SameReference() {
        Quantity<VolumeUnit> a=q(1,LITRE); assertEquals(a,a);
    }

    @Test
    void testEquality_NullUnit() {
        assertThrows(IllegalArgumentException.class,()->new Quantity<>(1,(VolumeUnit)null));
    }

    @Test
    void testEquality_NaNInput() {
        assertThrows(IllegalArgumentException.class,()->q(Double.NaN,LITRE));
    }

    @Test
    void testEquality_InfinityInput() {
        assertThrows(IllegalArgumentException.class,()->q(Double.POSITIVE_INFINITY,GALLON));
    }

    @Test
    void testEquality_TransitiveProperty() {
        Quantity<VolumeUnit> a=q(1,LITRE),b=q(1000,MILLILITRE),c=q(0.264172,GALLON); assertTrue(a.equals(b)&&b.equals(c)&&a.equals(c));
    }

    @Test
    void testEquality_SymmetricProperty() {
        assertEquals(q(1,LITRE).equals(q(0.264172,GALLON)),q(0.264172,GALLON).equals(q(1,LITRE)));
    }

    @Test
    void testEquality_ZeroValue() {
        assertEquals(q(0,LITRE),q(0,MILLILITRE));
    }

    @Test
    void testEquality_NegativeVolume() {
        assertEquals(q(-1,LITRE),q(-1000,MILLILITRE));
    }

    @Test
    void testEquality_LargeVolumeValue() {
        assertEquals(q(1000,LITRE),q(1e6,MILLILITRE));
    }

    @Test
    void testEquality_SmallVolumeValue() {
        assertEquals(q(0.001,LITRE),q(1,MILLILITRE));
    }

    @Test
    void testEquality_HashCodeEquivalent() {
        assertEquals(q(1,LITRE).hashCode(),q(0.264172,GALLON).hashCode());
    }

    @Test
    void testEquality_HashSetDeduplicates() {
        java.util.Set<Quantity<VolumeUnit>> set=new java.util.HashSet<>();set.add(q(1,LITRE));set.add(q(1000,MILLILITRE));assertEquals(1,set.size());
    }

    @Test
    void testConversion_LitreToMillilitre() {
        assertEquals(1000,q(1,LITRE).convertTo(MILLILITRE).getValue());
    }

    @Test
    void testConversion_MillilitreToLitre() {
        assertEquals(1,q(1000,MILLILITRE).convertTo(LITRE).getValue());
    }

    @Test
    void testConversion_GallonToLitre() {
        assertEquals(3.78541,q(1,GALLON).convertTo(LITRE).getValue());
    }

    @Test
    void testConversion_LitreToGallon() {
        assertEquals(1,q(3.78541,LITRE).convertTo(GALLON).getValue(),EPS);
    }

    @Test
    void testConversion_MillilitreToGallon() {
        assertEquals(0.264172,q(1000,MILLILITRE).convertTo(GALLON).getValue(),EPS);
    }

    @Test
    void testConversion_GallonToMillilitre() {
        assertEquals(3785.41,q(1,GALLON).convertTo(MILLILITRE).getValue(),EPS);
    }

    @Test
    void testConversion_SameUnit() {
        assertEquals(5,q(5,LITRE).convertTo(LITRE).getValue());
    }

    @Test
    void testConversion_ZeroValue() {
        assertEquals(0,q(0,LITRE).convertTo(MILLILITRE).getValue());
    }

    @Test
    void testConversion_NegativeValue() {
        assertEquals(-1000,q(-1,LITRE).convertTo(MILLILITRE).getValue());
    }

    @Test
    void testConversion_RoundTrip() {
        assertEquals(1.5,q(1.5,LITRE).convertTo(GALLON).convertTo(LITRE).getValue(),EPS);
    }

    @Test
    void testConversion_AllUnitPairs() {
        for(VolumeUnit a:VolumeUnit.values())for(VolumeUnit b:VolumeUnit.values())assertEquals(2.5,q(2.5,a).convertTo(b).convertTo(a).getValue(),EPS,a+"->"+b);
    }

    @Test
    void testConversion_NullTarget() {
        assertThrows(IllegalArgumentException.class,()->q(1,LITRE).convertTo(null));
    }

    @Test
    void testConversion_ImmutableSource() {
        Quantity<VolumeUnit> original=q(2,LITRE);original.convertTo(GALLON);assertEquals(2,original.getValue());
    }

    @Test
    void testAddition_SameUnit_LitrePlusLitre() {
        assertEquals(q(3,LITRE),q(1,LITRE).add(q(2,LITRE)));
    }

    @Test
    void testAddition_SameUnit_MillilitrePlusMillilitre() {
        assertEquals(q(1000,MILLILITRE),q(500,MILLILITRE).add(q(500,MILLILITRE)));
    }

    @Test
    void testAddition_CrossUnit_LitrePlusMillilitre() {
        assertEquals(q(2,LITRE),q(1,LITRE).add(q(1000,MILLILITRE)));
    }

    @Test
    void testAddition_CrossUnit_MillilitrePlusLitre() {
        assertEquals(q(2000,MILLILITRE),q(1000,MILLILITRE).add(q(1,LITRE)));
    }

    @Test
    void testAddition_CrossUnit_GallonPlusLitre() {
        assertEquals(2,q(1,GALLON).add(q(3.78541,LITRE)).getValue(),EPS);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Litre() {
        assertEquals(q(2,LITRE),q(1,LITRE).add(q(1000,MILLILITRE),LITRE));
    }

    @Test
    void testAddition_ExplicitTargetUnit_Millilitre() {
        assertEquals(2000,q(1,LITRE).add(q(1000,MILLILITRE),MILLILITRE).getValue());
    }

    @Test
    void testAddition_ExplicitTargetUnit_Gallon() {
        assertEquals(2,q(3.78541,LITRE).add(q(3.78541,LITRE),GALLON).getValue(),EPS);
    }

    @Test
    void testAddition_Commutativity() {
        assertEquals(q(1,LITRE).add(q(1000,MILLILITRE)),q(1000,MILLILITRE).add(q(1,LITRE)));
    }

    @Test
    void testAddition_WithZero() {
        assertEquals(q(5,LITRE),q(5,LITRE).add(q(0,MILLILITRE)));
    }

    @Test
    void testAddition_NegativeValues() {
        assertEquals(q(3,LITRE),q(5,LITRE).add(q(-2000,MILLILITRE)));
    }

    @Test
    void testAddition_LargeValues() {
        assertEquals(q(2e6,LITRE),q(1e6,LITRE).add(q(1e6,LITRE)));
    }

    @Test
    void testAddition_SmallValues() {
        assertEquals(0.003,q(0.001,LITRE).add(q(0.002,LITRE)).getValue(),EPS);
    }

    @Test
    void testAddition_NullOther() {
        assertThrows(IllegalArgumentException.class,()->q(1,LITRE).add((Quantity<VolumeUnit>)null));
    }

    @Test
    void testAddition_NullTarget() {
        assertThrows(IllegalArgumentException.class,()->q(1,LITRE).add(q(2,LITRE),(VolumeUnit)null));
    }

    @Test
    void testAddition_ImmutableOperands() {
        Quantity<VolumeUnit> x=q(1,LITRE),y=q(1000,MILLILITRE);x.add(y);assertEquals(1000,y.getValue());
    }

    @Test
    void testAddition_ExplicitTargetRespected() {
        assertEquals(GALLON,q(1,LITRE).add(q(1000,MILLILITRE),GALLON).getUnit());
    }

    @Test
    void testVolumeUnitEnum_LitreConstant() {
        assertEquals(1.0,LITRE.getConversionFactor());
    }

    @Test
    void testVolumeUnitEnum_MillilitreConstant() {
        assertEquals(0.001,MILLILITRE.getConversionFactor());
    }

    @Test
    void testVolumeUnitEnum_GallonConstant() {
        assertEquals(3.78541,GALLON.getConversionFactor());
    }

    @Test
    void testConvertToBaseUnit_LitreToLitre() {
        assertEquals(5.0,LITRE.convertToBaseUnit(5));
    }

    @Test
    void testConvertToBaseUnit_MillilitreToLitre() {
        assertEquals(1.0,MILLILITRE.convertToBaseUnit(1000));
    }

    @Test
    void testConvertToBaseUnit_GallonToLitre() {
        assertEquals(3.78541,GALLON.convertToBaseUnit(1));
    }

    @Test
    void testConvertFromBaseUnit_LitreToLitre() {
        assertEquals(2.0,LITRE.convertFromBaseUnit(2));
    }

    @Test
    void testConvertFromBaseUnit_LitreToMillilitre() {
        assertEquals(1000,MILLILITRE.convertFromBaseUnit(1));
    }

    @Test
    void testConvertFromBaseUnit_LitreToGallon() {
        assertEquals(1.0,GALLON.convertFromBaseUnit(3.78541),EPS);
    }

    @Test
    void testVolumeUnit_InvalidInputToBase() {
        assertThrows(IllegalArgumentException.class,()->GALLON.convertToBaseUnit(Double.NaN));
    }

    @Test
    void testVolumeUnit_InvalidInputFromBase() {
        assertThrows(IllegalArgumentException.class,()->GALLON.convertFromBaseUnit(Double.NEGATIVE_INFINITY));
    }

    @Test
    void testVolumeUnit_OverflowToBase() {
        assertThrows(IllegalArgumentException.class,()->GALLON.convertToBaseUnit(Double.MAX_VALUE));
    }

    @Test
    void testVolumeUnit_InterfaceImplementation() {
        assertTrue(IMeasurable.class.isAssignableFrom(VolumeUnit.class));
    }

    @Test
    void testVolumeUnit_UnitName() {
        assertEquals("GALLON",GALLON.getUnitName());
    }

    @Test
    void testGenericDemonstration_Equality() {
        assertTrue(QuantityMeasurementApp.demonstrateEquality(q(1,LITRE),q(1000,MILLILITRE)));
    }

    @Test
    void testGenericDemonstration_Conversion() {
        assertEquals(1000,QuantityMeasurementApp.demonstrateConversion(q(1,LITRE),MILLILITRE).getValue());
    }

    @Test
    void testGenericDemonstration_Addition() {
        assertEquals(2,QuantityMeasurementApp.demonstrateAddition(q(1,LITRE),q(1000,MILLILITRE)).getValue());
    }

    @Test
    void testGenericDemonstration_ExplicitAddition() {
        assertEquals(2000,QuantityMeasurementApp.demonstrateAddition(q(1,LITRE),q(1000,MILLILITRE),MILLILITRE).getValue());
    }

    @Test
    void testGenericQuantity_ToStringVolume() {
        assertEquals("Quantity{value=1.0, unit=LITRE}",q(1,LITRE).toString());
    }

}
