package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.apps.quantitymeasurement.TemperatureUnit.*;

/** UC14: offset-based temperature conversion and category-specific arithmetic caps. */
class TemperatureMeasurementTest {
    private static final double EPS = 1e-8;
    private static Quantity<TemperatureUnit> t(double value, TemperatureUnit unit) {
        return new Quantity<>(value, unit);
    }

    @Test
    void testCelsiusSame() {
        assertEquals(t(0,CELSIUS),t(0,CELSIUS));
    }

    @Test
    void testFahrenheitSame() {
        assertEquals(t(32,FAHRENHEIT),t(32,FAHRENHEIT));
    }

    @Test
    void testKelvinSame() {
        assertEquals(t(273.15,KELVIN),t(273.15,KELVIN));
    }

    @Test
    void testDifferentCelsius() {
        assertNotEquals(t(50,CELSIUS),t(100,CELSIUS));
    }

    @Test
    void testCelsiusToFahrenheitFreezing() {
        assertEquals(t(0,CELSIUS),t(32,FAHRENHEIT));
    }

    @Test
    void testCelsiusToKelvinFreezing() {
        assertEquals(t(0,CELSIUS),t(273.15,KELVIN));
    }

    @Test
    void testCelsiusToFahrenheitBoiling() {
        assertEquals(t(100,CELSIUS),t(212,FAHRENHEIT));
    }

    @Test
    void testCelsiusToKelvinBoiling() {
        assertEquals(t(100,CELSIUS),t(373.15,KELVIN));
    }

    @Test
    void testFahrenheitKelvin() {
        assertEquals(t(32,FAHRENHEIT),t(273.15,KELVIN));
    }

    @Test
    void testEqualMinusForty() {
        assertEquals(t(-40,CELSIUS),t(-40,FAHRENHEIT));
    }

    @Test
    void testSymmetry() {
        assertEquals(t(50,CELSIUS).equals(t(122,FAHRENHEIT)),t(122,FAHRENHEIT).equals(t(50,CELSIUS)));
    }

    @Test
    void testTransitivity() {
        assertTrue(t(0,CELSIUS).equals(t(32,FAHRENHEIT))&&t(32,FAHRENHEIT).equals(t(273.15,KELVIN))&&t(0,CELSIUS).equals(t(273.15,KELVIN)));
    }

    @Test
    void testSameReference() {
        Quantity<TemperatureUnit> q=t(20,CELSIUS);assertEquals(q,q);
    }

    @Test
    void testNullComparison() {
        assertNotEquals(t(20,CELSIUS),null);
    }

    @Test
    void testNullUnit() {
        assertThrows(IllegalArgumentException.class,()->new Quantity<>(100.0,(TemperatureUnit)null));
    }

    @Test
    void testInvalidNumber() {
        assertThrows(IllegalArgumentException.class,()->t(Double.NaN,CELSIUS));
    }

    @Test
    void testPositiveInfinity() {
        assertThrows(IllegalArgumentException.class,()->t(Double.POSITIVE_INFINITY,KELVIN));
    }

    @Test
    void testAgainstLength() {
        assertNotEquals(t(1,CELSIUS),new Quantity<>(1,LengthUnit.FEET));
    }

    @Test
    void testAgainstWeight() {
        assertNotEquals(t(1,CELSIUS),new Quantity<>(1,WeightUnit.KILOGRAM));
    }

    @Test
    void testAgainstVolume() {
        assertNotEquals(t(1,CELSIUS),new Quantity<>(1,VolumeUnit.LITRE));
    }

    @Test
    void testCelsiusFahrenheit100() {
        assertEquals(212,t(100,CELSIUS).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testFahrenheitCelsius32() {
        assertEquals(0,t(32,FAHRENHEIT).convertTo(CELSIUS).getValue(),EPS);
    }

    @Test
    void testCelsiusKelvin0() {
        assertEquals(273.15,t(0,CELSIUS).convertTo(KELVIN).getValue(),EPS);
    }

    @Test
    void testKelvinCelsius273() {
        assertEquals(0,t(273.15,KELVIN).convertTo(CELSIUS).getValue(),EPS);
    }

    @Test
    void testFahrenheitKelvin32() {
        assertEquals(273.15,t(32,FAHRENHEIT).convertTo(KELVIN).getValue(),EPS);
    }

    @Test
    void testKelvinFahrenheit273() {
        assertEquals(32,t(273.15,KELVIN).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testMinus40Conversion() {
        assertEquals(-40,t(-40,CELSIUS).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testAbsoluteZeroCelsiusKelvin() {
        assertEquals(0,t(-273.15,CELSIUS).convertTo(KELVIN).getValue(),EPS);
    }

    @Test
    void testAbsoluteZeroFahrenheit() {
        assertEquals(-459.67,t(0,KELVIN).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testSameUnitConversion() {
        assertEquals(5,t(5,CELSIUS).convertTo(CELSIUS).getValue());
    }

    @Test
    void testNegativeCelsiusFahrenheit() {
        assertEquals(-4,t(-20,CELSIUS).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testLargeCelsiusFahrenheit() {
        assertEquals(1832,t(1000,CELSIUS).convertTo(FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testAllRoundTrips() {
        for(TemperatureUnit a:TemperatureUnit.values())for(TemperatureUnit b:TemperatureUnit.values())assertEquals(42,t(42,a).convertTo(b).convertTo(a).getValue(),EPS,a+"->"+b);
    }

    @Test
    void testConversionNotMutatingSource() {
        Quantity<TemperatureUnit> q=t(100,CELSIUS);q.convertTo(FAHRENHEIT);assertEquals(100,q.getValue());
    }

    @Test
    void testConversionNewObject() {
        Quantity<TemperatureUnit> q=t(100,CELSIUS);assertNotSame(q,q.convertTo(CELSIUS));
    }

    @Test
    void testConversionInvalidTarget() {
        assertThrows(IllegalArgumentException.class,()->t(20,CELSIUS).convertTo(null));
    }

    @Test
    void testTemperatureAddRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(100,CELSIUS).add(t(50,CELSIUS)));
    }

    @Test
    void testTemperatureSubtractRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(100,CELSIUS).subtract(t(50,CELSIUS)));
    }

    @Test
    void testTemperatureDivideRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(100,CELSIUS).divide(t(50,CELSIUS)));
    }

    @Test
    void testCrossUnitAddRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(100,CELSIUS).add(t(212,FAHRENHEIT)));
    }

    @Test
    void testCrossUnitSubtractRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(100,CELSIUS).subtract(t(212,FAHRENHEIT)));
    }

    @Test
    void testExplicitTargetAddRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(20,CELSIUS).add(t(10,CELSIUS),FAHRENHEIT));
    }

    @Test
    void testExplicitTargetSubtractRejected() {
        assertThrows(UnsupportedOperationException.class,()->t(20,CELSIUS).subtract(t(10,CELSIUS),KELVIN));
    }

    @Test
    void testAdditionErrorMessage() {
        assertTrue(assertThrows(UnsupportedOperationException.class,()->t(20,CELSIUS).add(t(10,CELSIUS))).getMessage().contains("Temperature"));
    }

    @Test
    void testDivisionErrorMessage() {
        assertTrue(assertThrows(UnsupportedOperationException.class,()->t(20,CELSIUS).divide(t(10,CELSIUS))).getMessage().contains("divide"));
    }

    @Test
    void testTemperatureSupportsArithmeticFalse() {
        assertFalse(CELSIUS.supportsArithmetic());
    }

    @Test
    void testTemperatureSupportsAdditionFalse() {
        assertFalse(CELSIUS.supportsAddition());
    }

    @Test
    void testTemperatureSupportsSubtractionFalse() {
        assertFalse(KELVIN.supportsSubtraction());
    }

    @Test
    void testTemperatureSupportsDivisionFalse() {
        assertFalse(FAHRENHEIT.supportsDivision());
    }

    @Test
    void testLengthSupportsArithmeticTrue() {
        assertTrue(LengthUnit.FEET.supportsArithmetic());
    }

    @Test
    void testWeightSupportsAdditionTrue() {
        assertTrue(WeightUnit.KILOGRAM.supportsAddition());
    }

    @Test
    void testVolumeSupportsDivisionTrue() {
        assertTrue(VolumeUnit.GALLON.supportsDivision());
    }

    @Test
    void testInterfaceIsImplemented() {
        assertTrue(IMeasurable.class.isAssignableFrom(TemperatureUnit.class));
    }

    @Test
    void testUnitName() {
        assertEquals("CELSIUS",CELSIUS.getUnitName());
    }

    @Test
    void testAllConstants() {
        assertArrayEquals(new TemperatureUnit[]{CELSIUS,FAHRENHEIT,KELVIN},TemperatureUnit.values());
    }

    @Test
    void testConversionFactorMetadata() {
        assertEquals(1.0,FAHRENHEIT.getConversionFactor());
    }

    @Test
    void testDirectValidateOperation() {
        assertThrows(UnsupportedOperationException.class,()->CELSIUS.validateOperationSupport("addition"));
    }

    @Test
    void testDirectValidationNullOperation() {
        assertThrows(IllegalArgumentException.class,()->CELSIUS.validateOperationSupport(null));
    }

    @Test
    void testDefaultValidationAccepts() {
        assertDoesNotThrow(()->LengthUnit.FEET.validateOperationSupport("ADD"));
    }

    @Test
    void testDefaultUnknownOperationRejected() {
        assertThrows(IllegalArgumentException.class,()->LengthUnit.FEET.validateOperationSupport("MODULO"));
    }

    @Test
    void testUnitToBaseFahrenheit() {
        assertEquals(100,FAHRENHEIT.convertToBaseUnit(212),EPS);
    }

    @Test
    void testUnitFromBaseFahrenheit() {
        assertEquals(212,FAHRENHEIT.convertFromBaseUnit(100),EPS);
    }

    @Test
    void testUnitToBaseKelvin() {
        assertEquals(0,KELVIN.convertToBaseUnit(273.15),EPS);
    }

    @Test
    void testUnitFromBaseKelvin() {
        assertEquals(273.15,KELVIN.convertFromBaseUnit(0),EPS);
    }

    @Test
    void testUnitRejectsNan() {
        assertThrows(IllegalArgumentException.class,()->FAHRENHEIT.convertToBaseUnit(Double.NaN));
    }

    @Test
    void testUnitRejectsInfinity() {
        assertThrows(IllegalArgumentException.class,()->KELVIN.convertFromBaseUnit(Double.POSITIVE_INFINITY));
    }

    @Test
    void testGenericDemoEquality() {
        assertTrue(QuantityMeasurementApp.demonstrateEquality(t(0,CELSIUS),t(32,FAHRENHEIT)));
    }

    @Test
    void testGenericDemoConversion() {
        assertEquals(212,QuantityMeasurementApp.demonstrateConversion(t(100,CELSIUS),FAHRENHEIT).getValue(),EPS);
    }

    @Test
    void testGenericDemoAdditionRejected() {
        assertThrows(UnsupportedOperationException.class,()->QuantityMeasurementApp.demonstrateAddition(t(10,CELSIUS),t(20,CELSIUS)));
    }

    @Test
    void testGenericDemoSubtractionRejected() {
        assertThrows(UnsupportedOperationException.class,()->QuantityMeasurementApp.demonstrateSubtraction(t(10,CELSIUS),t(20,CELSIUS)));
    }

    @Test
    void testGenericDemoDivisionRejected() {
        assertThrows(UnsupportedOperationException.class,()->QuantityMeasurementApp.demonstrateDivision(t(10,CELSIUS),t(20,CELSIUS)));
    }

    @Test
    void testHashCodeCrossUnit() {
        assertEquals(t(0,CELSIUS).hashCode(),t(32,FAHRENHEIT).hashCode());
    }

    @Test
    void testHashSetCrossUnit() {
        java.util.Set<Quantity<TemperatureUnit>> s=new java.util.HashSet<>();s.add(t(0,CELSIUS));s.add(t(32,FAHRENHEIT));assertEquals(1,s.size());
    }

    @Test
    void testDifferentTemperaturesNotEqual() {
        assertNotEquals(t(0,CELSIUS),t(1,CELSIUS));
    }

    @Test
    void testNonTemperatureAdditionStillWorks() {
        assertEquals(2,new Quantity<>(1,LengthUnit.FEET).add(new Quantity<>(12,LengthUnit.INCHES)).getValue());
    }

    @Test
    void testNonTemperatureSubtractionStillWorks() {
        assertEquals(1,new Quantity<>(2,WeightUnit.KILOGRAM).subtract(new Quantity<>(1000,WeightUnit.GRAM)).getValue());
    }

    @Test
    void testNonTemperatureDivisionStillWorks() {
        assertEquals(2,new Quantity<>(10,VolumeUnit.LITRE).divide(new Quantity<>(5,VolumeUnit.LITRE)));
    }

}
