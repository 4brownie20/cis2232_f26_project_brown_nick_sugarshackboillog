package ca.hccis.sugarshackboillog.entity;

import java.util.ArrayList;

/**
 * Entity class to hold the input and the results of the boil log reports.
 *
 * @author Nick Brown
 * @since 2026-10-30
 */
public class ReportBoilLog {
    private String fuelType;
    private ArrayList<BoilLog> boilLogs;

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public ArrayList<BoilLog> getBoilLogs() {
        return boilLogs;
    }

    public void setBoilLogs(ArrayList<BoilLog> boilLogs) {
        this.boilLogs = boilLogs;
    }
}
