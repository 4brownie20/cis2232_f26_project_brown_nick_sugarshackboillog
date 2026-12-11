package ca.hccis.sugarshackboillog.bo;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Unit tests for the boil log business rule validation (BoilLogValidationBO).
 *
 * @author Nick Brown
 * @since 2026-12-10
 */
class BoilLogValidationBOTest {

    /**
     * Create a boil that meets all of the business rules so each test can
     * break one rule.
     */
    private BoilLog createValidBoilLog() {
        BoilLog boilLog = new BoilLog();
        boilLog.setBoilDate("2026-03-14");
        boilLog.setTapCount(150);
        boilLog.setSapVolume(860.0);
        boilLog.setSapBrix(2.0);
        boilLog.setBoilStartTime("08:30");
        boilLog.setBoilEndTime("15:45");
        boilLog.setFuelType("wood");
        boilLog.setFuelQuantity(1.2);
        boilLog.setSyrupProduced(18.0);
        return boilLog;
    }

    @Test
    void validate_validBoilLogHasNoErrors() {
        ArrayList<String> errors = BoilLogValidationBO.validate(createValidBoilLog());

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    void validate_endTimeBeforeStartTimeIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setBoilStartTime("15:45");
        boilLog.setBoilEndTime("08:30");

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).contains("end time"));
    }

    @Test
    void validate_futureBoilDateIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setBoilDate(LocalDate.now().plusDays(1).toString());

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).contains("future"));
    }

    @Test
    void validate_notARealDateIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setBoilDate("2026-13-45");

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    void validate_negativeAndZeroAmountsAreRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setTapCount(0);
        boilLog.setSapVolume(-5.0);
        boilLog.setFuelQuantity(0.0);

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        //tap count, sap volume and fuel quantity
        Assertions.assertEquals(3, errors.size());
    }

    @Test
    void validate_brixOverMaximumIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setSapBrix(25.0);

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).contains("brix"));
    }

    @Test
    void validate_syrupMoreThanSapIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setSyrupProduced(900.0);

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).contains("less than the sap volume"));
    }

    @Test
    void validate_unknownFuelTypeIsRejected() {
        BoilLog boilLog = createValidBoilLog();
        boilLog.setFuelType("coal");

        ArrayList<String> errors = BoilLogValidationBO.validate(boilLog);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.get(0).contains("Fuel type"));
    }

    @Test
    void validate_nullValuesAreLeftToSpringValidation() {
        //Empty form - the @NotNull annotations report these, so the business
        //rules should not fail with a null pointer
        ArrayList<String> errors = BoilLogValidationBO.validate(new BoilLog());

        Assertions.assertTrue(errors.isEmpty());
    }
}
