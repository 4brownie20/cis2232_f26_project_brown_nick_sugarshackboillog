package ca.hccis.sugarshackboillog.bo;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Business rule validation for the boil log.  These rules go beyond the Spring
 * validation annotations on the entity (which only check for nulls and
 * lengths).  Based on the class sample
 * (SkillsAssessmentSquashTechnicalValidationBO).
 *
 * The rules are checked by the MVC controller (BoilLogController), the REST
 * controller (BoilLogRestController) and the GraphQL controller
 * (BoilLogGraphQLController) so that a bad boil can not get into the database
 * by any route.
 *
 * Any value that is null is skipped here since the Spring validation
 * (@NotNull) already reports it.
 *
 * @author Nick Brown
 * @since 2026-12-10
 */
public class BoilLogValidationBO {

    /** Sap is normally 1 to 4 Brix.  Anything over this is not believable. */
    public static final double MAX_SAP_BRIX = 10;

    /**
     * Check all of the business rules for a boil log.
     *
     * Rules:
     * - boil date is a real yyyy-MM-dd date and not in the future
     * - tap count is at least 1
     * - sap volume is more than 0
     * - sap brix is more than 0 and no more than MAX_SAP_BRIX
     * - start and end times are real hh:mm times and the end is after the start
     * - fuel type is wood, propane, oil or electric
     * - fuel quantity is more than 0
     * - syrup produced is more than 0 and less than the sap volume
     *
     * @param boilLog the boil log to check
     * @return list of messages, one for each rule broken.  Empty if all rules
     * are met.
     * @author Nick Brown
     * @since 2026-12-10
     */
    public static ArrayList<String> validate(BoilLog boilLog) {

        ArrayList<String> errors = new ArrayList<>();

        if (boilLog == null) {
            errors.add("Boil log is required");
            return errors;
        }

        errors.addAll(validateBoilDate(boilLog));
        errors.addAll(validateTimes(boilLog));
        errors.addAll(validateAmounts(boilLog));
        errors.addAll(validateFuelType(boilLog));

        return errors;
    }

    /**
     * Check the boil date is a real date in the yyyy-MM-dd format and is not
     * in the future.
     *
     * @param boilLog the boil log to check
     * @return list of messages, empty if the date is acceptable
     * @author Nick Brown
     * @since 2026-12-10
     */
    public static ArrayList<String> validateBoilDate(BoilLog boilLog) {

        ArrayList<String> errors = new ArrayList<>();

        String boilDate = boilLog.getBoilDate();
        if (boilDate == null) {
            return errors;
        }

        if (boilDate.length() != 10) {
            errors.add("Boil date must be in the format yyyy-MM-dd");
            return errors;
        }

        try {
            LocalDate localDateBoilDate = LocalDate.parse(boilDate);
            if (localDateBoilDate.isAfter(LocalDate.now())) {
                errors.add("Boil date can not be in the future");
            }
        } catch (Exception e) {
            errors.add("Boil date is not a valid date (yyyy-MM-dd)");
        }

        return errors;
    }

    /**
     * Check the start and end times are real hh:mm times and that the boil
     * ended after it started.
     *
     * @param boilLog the boil log to check
     * @return list of messages, empty if the times are acceptable
     * @author Nick Brown
     * @since 2026-12-10
     */
    public static ArrayList<String> validateTimes(BoilLog boilLog) {

        ArrayList<String> errors = new ArrayList<>();

        if (boilLog.getBoilStartTime() == null || boilLog.getBoilEndTime() == null) {
            return errors;
        }

        LocalTime start = null;
        LocalTime end = null;

        try {
            start = LocalTime.parse(boilLog.getBoilStartTime());
        } catch (Exception e) {
            errors.add("Boil start time is not a valid time (hh:mm)");
        }

        try {
            end = LocalTime.parse(boilLog.getBoilEndTime());
        } catch (Exception e) {
            errors.add("Boil end time is not a valid time (hh:mm)");
        }

        //Only compare if both times could be read
        if (start != null && end != null && !end.isAfter(start)) {
            errors.add("Boil end time must be after the boil start time");
        }

        return errors;
    }

    /**
     * Check the numbers (tap count, sap volume, brix, fuel quantity and syrup
     * produced) are in a believable range.
     *
     * @param boilLog the boil log to check
     * @return list of messages, empty if the numbers are acceptable
     * @author Nick Brown
     * @since 2026-12-10
     */
    public static ArrayList<String> validateAmounts(BoilLog boilLog) {

        ArrayList<String> errors = new ArrayList<>();

        if (boilLog.getTapCount() != null && boilLog.getTapCount() < 1) {
            errors.add("Tap count must be at least 1");
        }

        if (boilLog.getSapVolume() != null && boilLog.getSapVolume() <= 0) {
            errors.add("Sap volume must be more than 0");
        }

        if (boilLog.getSapBrix() != null && (boilLog.getSapBrix() <= 0 || boilLog.getSapBrix() > MAX_SAP_BRIX)) {
            errors.add("Sap brix must be more than 0 and no more than " + (int) MAX_SAP_BRIX);
        }

        if (boilLog.getFuelQuantity() != null && boilLog.getFuelQuantity() <= 0) {
            errors.add("Fuel quantity must be more than 0");
        }

        if (boilLog.getSyrupProduced() != null) {
            if (boilLog.getSyrupProduced() <= 0) {
                errors.add("Syrup produced must be more than 0");
            } else if (boilLog.getSapVolume() != null && boilLog.getSapVolume() > 0
                    && boilLog.getSyrupProduced() >= boilLog.getSapVolume()) {
                //Only compared when the sap volume is itself valid, so the
                //user is not shown two messages for one bad value
                errors.add("Syrup produced must be less than the sap volume");
            }
        }

        return errors;
    }

    /**
     * Check the fuel type is one that has a price (wood, propane, oil or
     * electric).  The web form uses a drop down, but the REST and GraphQL
     * services accept any text so this is checked here as well.
     *
     * @param boilLog the boil log to check
     * @return list of messages, empty if the fuel type is acceptable
     * @author Nick Brown
     * @since 2026-12-10
     */
    public static ArrayList<String> validateFuelType(BoilLog boilLog) {

        ArrayList<String> errors = new ArrayList<>();

        String fuelType = boilLog.getFuelType();
        if (fuelType == null) {
            return errors;
        }

        boolean known = fuelType.equalsIgnoreCase(BoilLogBO.FUEL_WOOD)
                || fuelType.equalsIgnoreCase(BoilLogBO.FUEL_PROPANE)
                || fuelType.equalsIgnoreCase(BoilLogBO.FUEL_OIL)
                || fuelType.equalsIgnoreCase(BoilLogBO.FUEL_ELECTRIC);

        if (!known) {
            errors.add("Fuel type must be wood, propane, oil or electric");
        }

        return errors;
    }
}
