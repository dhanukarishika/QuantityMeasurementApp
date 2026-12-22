package com.apps.quantitymeasurement;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** UC13: DRY arithmetic delegation and UC12 behavior-preserving regression. */
class CentralizedArithmeticTest {
    private static final double EPS = 1e-6;
    private static Quantity<LengthUnit> length(double value, LengthUnit unit) {
        return new Quantity<>(value, unit);
    }
    private static Quantity<WeightUnit> weight(double value, WeightUnit unit) {
        return new Quantity<>(value, unit);
    }
    private static Quantity<VolumeUnit> volume(double value, VolumeUnit unit) {
        return new Quantity<>(value, unit);
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Quantity raw(Quantity<?> value) {
        return (Quantity) value;
    }
    private static Method privateMethod(String name, Class<?>... parameters)
            throws Exception {
        Method method = Quantity.class.getDeclaredMethod(name, parameters);
        assertTrue(Modifier.isPrivate(method.getModifiers()));
        method.setAccessible(true);
        return method;
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Class<? extends Enum> operationType() {
        return (Class<? extends Enum>) Arrays.stream(Quantity.class.getDeclaredClasses())
                .filter(type -> type.getSimpleName().equals("ArithmeticOperation"))
                .findFirst().orElseThrow();
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumOperation(String name) {
        return Enum.valueOf(operationType(), name);
    }
    private static double computed(String operation, double a, double b)
            throws Exception {
        Object instance = enumOperation(operation);
        Method method = instance.getClass().getDeclaredMethod("compute", double.class, double.class);
        method.setAccessible(true);
        try {
            return (double) method.invoke(instance, a, b);
        } catch (InvocationTargetException exception) {
            throw (RuntimeException) exception.getCause();
        }
    }
    private static double baseOperation(Quantity<?> first, Quantity<?> second, String operation)
            throws Exception {
        Method method = privateMethod("performBaseArithmetic", Quantity.class, operationType());
        return (double) method.invoke(first, second, enumOperation(operation));
    }

    @Test void testArithmeticOperation_Add() throws Exception {
        assertEquals(15.0, computed("ADD", 10, 5));
    }
    @Test void testArithmeticOperation_Subtract() throws Exception {
        assertEquals(5.0, computed("SUBTRACT", 10, 5));
    }
    @Test void testArithmeticOperation_Divide() throws Exception {
        assertEquals(2.0, computed("DIVIDE", 10, 5));
    }
    @Test void testArithmeticOperation_DivideByZero() {
        assertThrows(ArithmeticException.class, () -> computed("DIVIDE", 10, 0));
    }
    @Test void testEnumConstant_ADD_CorrectlyAdds() throws Exception {
        assertEquals(10.0, computed("ADD", 7, 3));
    }
    @Test void testEnumConstant_SUBTRACT_CorrectlySubtracts() throws Exception {
        assertEquals(4.0, computed("SUBTRACT", 7, 3));
    }
    @Test void testEnumConstant_DIVIDE_CorrectlyDivides() throws Exception {
        assertEquals(3.5, computed("DIVIDE", 7, 2));
    }
    @Test void testRefactoring_Add_DelegatesViaHelper() throws Exception {
        assertEquals(2.0, baseOperation(length(1, LengthUnit.FEET),
                length(12, LengthUnit.INCHES), "ADD"));
    }
    @Test void testRefactoring_Subtract_DelegatesViaHelper() throws Exception {
        assertEquals(9.5, baseOperation(length(10, LengthUnit.FEET),
                length(6, LengthUnit.INCHES), "SUBTRACT"));
    }
    @Test void testRefactoring_Divide_DelegatesViaHelper() throws Exception {
        assertEquals(2.0, baseOperation(weight(10, WeightUnit.KILOGRAM),
                weight(5, WeightUnit.KILOGRAM), "DIVIDE"));
    }
    @Test void testHelper_BaseUnitConversion() throws Exception {
        assertEquals(2.0, baseOperation(volume(1000, VolumeUnit.MILLILITRE),
                volume(1, VolumeUnit.LITRE), "ADD"));
    }
    @Test void testHelper_ResultConversion() {
        assertEquals(24.0, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES), LengthUnit.INCHES).getValue());
    }
    @Test void testNullOperand_ConsistentAcrossOperations() {
        Quantity<LengthUnit> a = length(1, LengthUnit.FEET);
        String add = assertThrows(IllegalArgumentException.class,
                () -> a.add((Quantity<LengthUnit>) null)).getMessage();
        String subtract = assertThrows(IllegalArgumentException.class,
                () -> a.subtract((Quantity<LengthUnit>) null)).getMessage();
        String divide = assertThrows(IllegalArgumentException.class,
                () -> a.divide(null)).getMessage();
        assertEquals(add, subtract);
        assertEquals(subtract, divide);
    }
    @Test void testCrossCategory_ConsistentAcrossOperations() {
        Quantity wrong = raw(weight(1, WeightUnit.KILOGRAM));
        Quantity first = raw(length(1, LengthUnit.FEET));
        String add = assertThrows(IllegalArgumentException.class,
                () -> first.add(wrong)).getMessage();
        String subtract = assertThrows(IllegalArgumentException.class,
                () -> first.subtract(wrong)).getMessage();
        String divide = assertThrows(IllegalArgumentException.class,
                () -> first.divide(wrong)).getMessage();
        assertEquals(add, subtract);
        assertEquals(subtract, divide);
    }
    @Test void testValidation_NullTargets() {
        Quantity<LengthUnit> a = length(1, LengthUnit.FEET);
        Quantity<LengthUnit> b = length(12, LengthUnit.INCHES);
        assertThrows(IllegalArgumentException.class, () -> a.add(b, (LengthUnit) null));
        assertThrows(IllegalArgumentException.class, () -> a.subtract(b, (LengthUnit) null));
    }
    @Test void testValidation_NonFiniteConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> length(Double.NaN, LengthUnit.FEET));
        assertThrows(IllegalArgumentException.class,
                () -> weight(Double.POSITIVE_INFINITY, WeightUnit.KILOGRAM));
    }
    @Test void testHelper_PrivateVisibility() throws Exception {
        privateMethod("performBaseArithmetic", Quantity.class, operationType());
    }
    @Test void testValidation_Helper_PrivateVisibility() throws Exception {
        privateMethod("validateArithmeticOperands", Quantity.class, IMeasurable.class, boolean.class);
    }
    @Test void testEnum_PrivateVisibility() {
        assertTrue(Modifier.isPrivate(operationType().getModifiers()));
    }
    @Test void testRounding_Helper_Accuracy() throws Exception {
        assertEquals(1.23, (double) privateMethod("roundToTwoDecimals", double.class)
                .invoke(null, 1.234567));
    }
    @Test void testAddition_UC12_FullPrecisionPreserved() {
        assertEquals(0.003, length(0.001, LengthUnit.FEET)
                .add(length(0.002, LengthUnit.FEET)).getValue(), EPS);
    }
    @Test void testSubtraction_UC12_TwoDecimalsPreserved() {
        assertEquals(1.24, length(2, LengthUnit.FEET)
                .subtract(length(0.764, LengthUnit.FEET)).getValue());
    }
    @Test void testDivision_UC12_RawPrecisionPreserved() {
        assertEquals(1.0 / 3.0,
                length(1, LengthUnit.FEET).divide(length(3, LengthUnit.FEET)), 1e-15);
    }
    @Test void testImplicitTargetUnit_Add() {
        assertEquals(LengthUnit.FEET, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES)).getUnit());
    }
    @Test void testImplicitTargetUnit_Subtract() {
        assertEquals(LengthUnit.FEET, length(10, LengthUnit.FEET)
                .subtract(length(6, LengthUnit.INCHES)).getUnit());
    }
    @Test void testExplicitTargetUnit_Add() {
        assertEquals(LengthUnit.INCHES, length(1, LengthUnit.FEET)
                .add(length(12, LengthUnit.INCHES), LengthUnit.INCHES).getUnit());
    }
    @Test void testExplicitTargetUnit_Subtract() {
        assertEquals(114, length(10, LengthUnit.FEET)
                .subtract(length(6, LengthUnit.INCHES), LengthUnit.INCHES).getValue());
    }
    @Test void testDivision_ByZero() {
        assertThrows(ArithmeticException.class,
                () -> length(2, LengthUnit.FEET).divide(length(0, LengthUnit.FEET)));
    }
    @Test void testAddition_Overflow() {
        assertThrows(IllegalArgumentException.class,
                () -> length(Double.MAX_VALUE, LengthUnit.FEET)
                        .add(length(Double.MAX_VALUE, LengthUnit.FEET)));
    }
    @Test void testSubtraction_Overflow() {
        assertThrows(IllegalArgumentException.class,
                () -> length(Double.MAX_VALUE, LengthUnit.FEET)
                        .subtract(length(-Double.MAX_VALUE, LengthUnit.FEET)));
    }
    @Test void testDivision_Overflow() {
        assertThrows(ArithmeticException.class,
                () -> length(Double.MAX_VALUE, LengthUnit.FEET)
                        .divide(length(1e-300, LengthUnit.FEET)));
    }
    @Test void testAllOperations_AcrossAllCategories() {
        assertEquals(3, length(1, LengthUnit.FEET)
                .add(length(2, LengthUnit.FEET)).getValue());
        assertEquals(1, weight(2, WeightUnit.KILOGRAM)
                .subtract(weight(1, WeightUnit.KILOGRAM)).getValue());
        assertEquals(2, volume(10, VolumeUnit.LITRE)
                .divide(volume(5, VolumeUnit.LITRE)));
    }
    @Test void testImmutability_AfterAllOperations() {
        Quantity<LengthUnit> a = length(10, LengthUnit.FEET);
        Quantity<LengthUnit> b = length(2, LengthUnit.FEET);
        a.add(b); a.subtract(b); a.divide(b);
        assertEquals(10.0, a.getValue());
        assertEquals(2.0, b.getValue());
    }
    @Test void testArithmetic_Chain_Operations() {
        assertEquals(4, length(10, LengthUnit.FEET)
                .add(length(2, LengthUnit.FEET))
                .subtract(length(4, LengthUnit.FEET))
                .divide(length(2, LengthUnit.FEET)));
    }
    @Test void testRefactoring_NoBehaviorChange_LargeDataset() {
        for (int i = 1; i <= 1000; i++) {
            Quantity<LengthUnit> a = length(i, LengthUnit.FEET);
            Quantity<LengthUnit> b = length(12, LengthUnit.INCHES);
            assertEquals(i + 1.0, a.add(b).getValue(), EPS);
            assertEquals(i - 1.0, a.subtract(b).getValue(), EPS);
            assertEquals(i, a.divide(b), EPS);
        }
    }
    @Test void testHashCode_AndEquality_Unaffected() {
        Quantity<LengthUnit> a = length(1, LengthUnit.FEET);
        Quantity<LengthUnit> b = length(12, LengthUnit.INCHES);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
    @Test void testSameCategoryAdditionAndSubtraction() {
        assertEquals(2.0, volume(3, VolumeUnit.LITRE)
                .subtract(volume(1, VolumeUnit.LITRE)).getValue());
    }
    @Test void testPublicApiSignaturesUnchanged() throws Exception {
        assertEquals(Quantity.class, Quantity.class.getMethod("add", Quantity.class).getReturnType());
        assertEquals(Quantity.class, Quantity.class.getMethod("subtract", Quantity.class).getReturnType());
        assertEquals(double.class, Quantity.class.getMethod("divide", Quantity.class).getReturnType());
    }
}
