package com.apps.quantitymeasurement;

/**
 * Contract implemented by units in any compatible measurement category.
 * Conversions are relative to that category's base unit.
 */
public interface IMeasurable {
    double getConversionFactor();
    double convertToBaseUnit(double value);
    double convertFromBaseUnit(double baseValue);
    String getUnitName();

    /**
     * Canonical equality resolution in base units. Default is suitable for length;
     * a category with approximate published factors may choose another resolution.
     */
    default double equalityResolution() {
        return 1e-12;
    }
}
