package com.apps.quantitymeasurement;

import com.apps.quantitymeasurement.controller.QuantityMeasurementController;
import com.apps.quantitymeasurement.exceptions.QuantityMeasurementException;
import com.apps.quantitymeasurement.model.*;
import com.apps.quantitymeasurement.repository.*;
import com.apps.quantitymeasurement.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

/** UC15: N-tier architecture, service/controller isolation and persistent history. */
class NTierArchitectureTest {
    @TempDir Path tempDir;

    private QuantityDTO dto(double value, String unit, String category) {
        return new QuantityDTO(value, unit, category);
    }
    private IQuantityMeasurementRepository repository() {
        return QuantityMeasurementCacheRepository.forFile(tempDir.resolve("history.ser"));
    }
    private QuantityMeasurementController controller(IQuantityMeasurementRepository repository) {
        return new QuantityMeasurementController(new QuantityMeasurementServiceImpl(repository));
    }
    private QuantityDTO ft(double value) { return dto(value, "FEET", "LENGTH"); }
    private QuantityDTO in(double value) { return dto(value, "INCHES", "LENGTH"); }
    private QuantityDTO kg(double value) { return dto(value, "KILOGRAM", "WEIGHT"); }
    private QuantityDTO c(double value) { return dto(value, "CELSIUS", "TEMPERATURE"); }

    @Test void testDtoValueAndUnit() {
        assertEquals("FEET", ft(1).getUnit());
    }
    @Test void testDtoCategory() {
        assertEquals("LENGTH", ft(1).getMeasurementType());
    }
    @Test void testDtoNormalizesInput() {
        assertEquals("FEET", dto(1," feet "," length ").getUnit());
    }
    @Test void testDtoRejectsNaN() {
        assertThrows(IllegalArgumentException.class, () -> dto(Double.NaN,"FEET","LENGTH"));
    }
    @Test void testDtoRejectsBlankUnit() {
        assertThrows(IllegalArgumentException.class, () -> dto(1," ","LENGTH"));
    }
    @Test void testDtoRejectsNullCategory() {
        assertThrows(NullPointerException.class, () -> dto(1,"FEET",null));
    }
    @Test void testModelStoresTypedUnit() {
        QuantityModel<LengthUnit> model = new QuantityModel<>(1,LengthUnit.FEET);
        assertEquals(LengthUnit.FEET,model.getUnit());
    }
    @Test void testModelCreatesGenericQuantity() {
        assertEquals(12,new QuantityModel<>(1,LengthUnit.FEET)
                .toQuantity().convertTo(LengthUnit.INCHES).getValue());
    }
    @Test void testEntitySingleOperand() {
        QuantityMeasurementEntity entity = QuantityMeasurementEntity.converted("CONVERT",ft(1),in(12));
        assertEquals("CONVERT",entity.getOperation());
    }
    @Test void testEntityBinaryOperand() {
        QuantityMeasurementEntity entity = QuantityMeasurementEntity.arithmetic("ADD",ft(1),in(12),ft(2));
        assertEquals(12,entity.getSecondOperand().getValue());
    }
    @Test void testEntityError() {
        assertTrue(QuantityMeasurementEntity.failure("ADD",c(10),c(20),"Unsupported").hasError());
    }
    @Test void testEntityToStringSuccess() {
        assertTrue(QuantityMeasurementEntity.comparison(ft(1),in(12),true).toString().contains("true"));
    }
    @Test void testEntityToStringError() {
        assertTrue(QuantityMeasurementEntity.failure("ADD",c(10),c(20),"Unsupported")
                .toString().contains("Unsupported"));
    }
    @Test void testEntityUniqueIds() {
        assertNotEquals(QuantityMeasurementEntity.comparison(ft(1),in(12),true).getId(),
                QuantityMeasurementEntity.comparison(ft(1),in(12),true).getId());
    }
    @Test void testRepositoryStartsEmpty() {
        assertTrue(repository().getAllMeasurements().isEmpty());
    }
    @Test void testRepositorySavesAndFindsRecord() {
        IQuantityMeasurementRepository repository = repository();
        QuantityMeasurementEntity entity = QuantityMeasurementEntity.comparison(ft(1),in(12),true);
        repository.save(entity);
        assertEquals(entity.getId(),repository.findById(entity.getId()).orElseThrow().getId());
    }
    @Test void testRepositoryReturnsSnapshot() {
        IQuantityMeasurementRepository repository = repository();
        repository.save(QuantityMeasurementEntity.comparison(ft(1),in(12),true));
        assertThrows(UnsupportedOperationException.class, () -> repository.getAllMeasurements().clear());
    }
    @Test void testRepositoryReloadsDiskHistory() {
        Path p = tempDir.resolve("saved.ser");
        IQuantityMeasurementRepository first = QuantityMeasurementCacheRepository.forFile(p);
        first.save(QuantityMeasurementEntity.comparison(ft(1),in(12),true));
        assertEquals(1,QuantityMeasurementCacheRepository.forFile(p).getAllMeasurements().size());
    }
    @Test void testRepositoryMultipleRecordsPersisted() {
        Path p = tempDir.resolve("multi.ser");
        IQuantityMeasurementRepository first = QuantityMeasurementCacheRepository.forFile(p);
        first.save(QuantityMeasurementEntity.comparison(ft(1),in(12),true));
        first.save(QuantityMeasurementEntity.comparison(ft(2),in(24),true));
        assertEquals(2,QuantityMeasurementCacheRepository.forFile(p).getAllMeasurements().size());
    }
    @Test void testServiceEqualitySameUnit() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).compare(ft(1),ft(1)).getEqualityResult());
    }
    @Test void testServiceEqualityDifferentUnit() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).compare(ft(1),in(12)).getEqualityResult());
    }
    @Test void testServiceCrossCategoryReturnsError() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).compare(ft(1),kg(1)).hasError());
    }
    @Test void testServiceConversion() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).convert(ft(1),"INCHES");
        assertEquals(12,entity.getResultQuantity().getValue());
    }
    @Test void testServiceAddition() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).add(ft(1),in(12),null);
        assertEquals(2,entity.getResultQuantity().getValue());
    }
    @Test void testServiceAdditionTarget() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).add(ft(1),in(12),"INCHES");
        assertEquals(24,entity.getResultQuantity().getValue());
    }
    @Test void testServiceSubtraction() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).subtract(ft(2),in(6),null);
        assertEquals(1.5,entity.getResultQuantity().getValue());
    }
    @Test void testServiceDivision() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).divide(ft(2),in(12));
        assertEquals(2.0,entity.getScalarResult().doubleValue());
    }
    @Test void testServiceDivisionByZeroReturnsError() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).divide(ft(1),ft(0)).hasError());
    }
    @Test void testServiceTemperatureAdditionReturnsError() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).add(c(100),c(50),null).hasError());
    }
    @Test void testServiceTemperatureConversion() {
        QuantityMeasurementEntity entity = new QuantityMeasurementServiceImpl(repository()).convert(c(100),"FAHRENHEIT");
        assertEquals(212,entity.getResultQuantity().getValue());
    }
    @Test void testServiceInvalidUnitError() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).convert(ft(1),"INVALID").hasError());
    }
    @Test void testServiceInvalidCategoryError() {
        assertTrue(new QuantityMeasurementServiceImpl(repository()).convert(
                dto(1,"UNIT","UNKNOWN"),"FEET").hasError());
    }
    @Test void testServiceRecordsErrorInRepository() {
        IQuantityMeasurementRepository r = repository();
        new QuantityMeasurementServiceImpl(r).add(c(10),c(20),null);
        assertTrue(r.getAllMeasurements().get(0).hasError());
    }
    @Test void testServiceRecordsSuccessInRepository() {
        IQuantityMeasurementRepository r = repository();
        new QuantityMeasurementServiceImpl(r).add(ft(1),in(12),null);
        assertEquals("ADD",r.getAllMeasurements().get(0).getOperation());
    }
    @Test void testControllerComparisonDelegates() {
        assertTrue(controller(repository()).performComparison(ft(1),in(12)).getEqualityResult());
    }
    @Test void testControllerConversionDelegates() {
        assertEquals(12,controller(repository()).performConversion(ft(1),"INCHES")
                .getResultQuantity().getValue());
    }
    @Test void testControllerAdditionDelegates() {
        assertEquals(2,controller(repository()).performAddition(ft(1),in(12))
                .getResultQuantity().getValue());
    }
    @Test void testControllerSubtractionDelegates() {
        assertEquals(1,controller(repository()).performSubtraction(ft(2),ft(1))
                .getResultQuantity().getValue());
    }
    @Test void testControllerDivisionDelegates() {
        assertEquals(2.0,controller(repository()).performDivision(ft(2),ft(1))
                .getScalarResult().doubleValue());
    }
    @Test void testControllerReturnsError() {
        assertTrue(controller(repository()).performAddition(c(10),c(20)).hasError());
    }
    @Test void testControllerNullServiceRejected() {
        assertThrows(NullPointerException.class,()->new QuantityMeasurementController(null));
    }
    @Test void testServiceNullRepositoryRejected() {
        assertThrows(NullPointerException.class,()->new QuantityMeasurementServiceImpl(null));
    }
    @Test void testEndToEndQuantityHistory() {
        IQuantityMeasurementRepository r=repository();
        QuantityMeasurementController c=controller(r);
        c.performAddition(ft(1),in(12));
        c.performDivision(ft(2),ft(1));
        assertEquals(2,r.getAllMeasurements().size());
    }
    @Test void testWeightThroughSameService() {
        assertEquals(2000,new QuantityMeasurementServiceImpl(repository())
                .add(kg(1),dto(1000,"GRAM","WEIGHT"),"GRAM")
                .getResultQuantity().getValue());
    }
    @Test void testVolumeThroughSameService() {
        assertEquals(2,new QuantityMeasurementServiceImpl(repository())
                .add(dto(1,"LITRE","VOLUME"),dto(1000,"MILLILITRE","VOLUME"),null)
                .getResultQuantity().getValue());
    }
    @Test void testScalarDivisionUnitless() {
        assertNull(new QuantityMeasurementServiceImpl(repository())
                .divide(ft(2),ft(1)).getResultQuantity());
    }
}
