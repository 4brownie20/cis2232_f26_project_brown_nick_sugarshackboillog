package ca.hccis.sugarshackboillog.bo;

import ca.hccis.sugarshackboillog.dao.BoilLogDAO;
import ca.hccis.sugarshackboillog.entity.BoilLog;
import ca.hccis.sugarshackboillog.util.CisUtilityFile;

import java.util.ArrayList;

/**
 * Business logic for the boil log.
 *
 * @author Nick Brown
 * @since 2026-10-30
 */
public class BoilLogBO {

    /**
     * Get the boils for a fuel type for the report and write them to a file.
     *
     * @param fuelType fuel type entered by the user
     * @return list of boils found
     * @author Nick Brown
     * @since 2026-10-30
     */
    public ArrayList<BoilLog> processSelectAllByFuelType(String fuelType) {

        //**********************************************************************
        // The requirements state that jdbc is to be used to obtain the data
        // for the report.
        //**********************************************************************
        BoilLogDAO boilLogDAO = new BoilLogDAO();
        ArrayList<BoilLog> boilLogs = boilLogDAO.selectAllByFuelType(fuelType);

        //Also write the report to a file
        if (boilLogs != null) {
            CisUtilityFile.writeReportToFile("boilLogFuelTypeReport", boilLogs);
        }

        return boilLogs;
    }

    //**************************************************************************
    // Sprint 3 - calculations done when an add/edit is submitted.  These were
    // taken from assignment 3 (BoilLogBO.calculate) and changed to use the jpa
    // entity.  The full package name is used for the jpa BoilLog since the
    // entity.BoilLog class (used by the report above) has the same name.
    //**************************************************************************

    public static final double RULE_OF_86 = 86;
    public static final double PERCENT = 100;

    public static final String FUEL_WOOD = "wood";
    public static final String FUEL_PROPANE = "propane";
    public static final String FUEL_OIL = "oil";
    public static final String FUEL_ELECTRIC = "electric";

    public static final double PRICE_WOOD = 150.00;     // per cord
    public static final double PRICE_PROPANE = 0.83;    // per litre
    public static final double PRICE_OIL = 2.10;        // per litre
    public static final double PRICE_ELECTRIC = 0.15;   // per kWh

    /**
     * Do both calculations for the boil log and store the results in the
     * boil log (boilEfficiency and costPerLitre).
     *
     * @param boilLog the boil log to calculate
     * @author Nick Brown
     * @since 2026-11-20
     */
    public static void calculate(ca.hccis.sugarshackboillog.jpa.entity.BoilLog boilLog) {
        if (boilLog == null) {
            return;
        }

        boilLog.setBoilEfficiency(calculateBoilEfficiency(boilLog));
        boilLog.setCostPerLitre(calculateCostPerLitre(boilLog));
    }

    /**
     * Calculate the boil efficiency, which is the actual syrup produced
     * against the predicted syrup (%).  The Rule of 86 gives the litres of
     * sap needed per litre of syrup.
     *
     * @param boilLog the boil log to calculate
     * @return the boil efficiency (%), or 0 if it can't be calculated
     * @author Nick Brown
     * @since 2026-11-20
     */
    public static double calculateBoilEfficiency(ca.hccis.sugarshackboillog.jpa.entity.BoilLog boilLog) {
        if (boilLog == null || boilLog.getSapBrix() == null || boilLog.getSapVolume() == null
                || boilLog.getSyrupProduced() == null) {
            return 0;
        }

        // These would cause a divide by zero or are not valid values
        if (boilLog.getSapBrix() <= 0 || boilLog.getSapVolume() <= 0 || boilLog.getSyrupProduced() < 0) {
            return 0;
        }

        double sapRatio = RULE_OF_86 / boilLog.getSapBrix();
        double predictedSyrup = boilLog.getSapVolume() / sapRatio;

        return boilLog.getSyrupProduced() / predictedSyrup * PERCENT;
    }

    /**
     * Calculate the fuel cost per litre of syrup produced.
     *
     * @param boilLog the boil log to calculate
     * @return the fuel cost per litre of syrup, or 0 if it can't be calculated
     * @author Nick Brown
     * @since 2026-11-20
     */
    public static double calculateCostPerLitre(ca.hccis.sugarshackboillog.jpa.entity.BoilLog boilLog) {
        if (boilLog == null || boilLog.getSyrupProduced() == null || boilLog.getFuelQuantity() == null) {
            return 0;
        }

        // These would cause a divide by zero or are not valid values
        if (boilLog.getSyrupProduced() <= 0 || boilLog.getFuelQuantity() < 0) {
            return 0;
        }

        double unitPrice = getUnitPrice(boilLog.getFuelType());
        double fuelCost = boilLog.getFuelQuantity() * unitPrice;

        return fuelCost / boilLog.getSyrupProduced();
    }

    /**
     * Look up the unit price for the fuel type.
     *
     * @param fuelType wood, propane, oil or electric
     * @return the unit price, or 0 if the fuel type is not known
     * @author Nick Brown
     * @since 2026-11-20
     */
    private static double getUnitPrice(String fuelType) {
        if (fuelType == null) {
            return 0;
        }

        if (fuelType.equalsIgnoreCase(FUEL_WOOD)) {
            return PRICE_WOOD;
        } else if (fuelType.equalsIgnoreCase(FUEL_PROPANE)) {
            return PRICE_PROPANE;
        } else if (fuelType.equalsIgnoreCase(FUEL_OIL)) {
            return PRICE_OIL;
        } else if (fuelType.equalsIgnoreCase(FUEL_ELECTRIC)) {
            return PRICE_ELECTRIC;
        }

        return 0;
    }

}
