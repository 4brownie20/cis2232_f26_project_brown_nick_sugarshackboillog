package ca.hccis.sugarshackboillog.entity;

/**
 * Represents one boil session at the sugar shack.  Used to hold the rows
 * returned by the jdbc report queries.
 *
 * @author Nick Brown
 * @since 2026-10-30
 */
public class BoilLog {

    private int boilId;              // Unique id for the boil
    private String boilDate;         // Date of the boil (yyyy-MM-dd)
    private int tapCount;            // Number of taps
    private double sapVolume;        // Litres of sap boiled
    private double sapBrix;          // Sugar content of the sap (Brix)
    private String boilStartTime;    // Time the fire was lit (hh:mm)
    private String boilEndTime;      // Time the last batch came off (hh:mm)
    private String fuelType;         // Wood, propane, oil, electric
    private double fuelQuantity;     // Fuel burned, in the unit for the fuel type
    private double syrupProduced;    // Litres of finished syrup
    private double boilEfficiency;   // Calculated - actual yield vs predicted yield (%)
    private double costPerLitre;     // Calculated - fuel cost per litre of syrup

    public int getBoilId() {
        return boilId;
    }

    public void setBoilId(int boilId) {
        this.boilId = boilId;
    }

    public String getBoilDate() {
        return boilDate;
    }

    public void setBoilDate(String boilDate) {
        this.boilDate = boilDate;
    }

    public int getTapCount() {
        return tapCount;
    }

    public void setTapCount(int tapCount) {
        this.tapCount = tapCount;
    }

    public double getSapVolume() {
        return sapVolume;
    }

    public void setSapVolume(double sapVolume) {
        this.sapVolume = sapVolume;
    }

    public double getSapBrix() {
        return sapBrix;
    }

    public void setSapBrix(double sapBrix) {
        this.sapBrix = sapBrix;
    }

    public String getBoilStartTime() {
        return boilStartTime;
    }

    public void setBoilStartTime(String boilStartTime) {
        this.boilStartTime = boilStartTime;
    }

    public String getBoilEndTime() {
        return boilEndTime;
    }

    public void setBoilEndTime(String boilEndTime) {
        this.boilEndTime = boilEndTime;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public double getFuelQuantity() {
        return fuelQuantity;
    }

    public void setFuelQuantity(double fuelQuantity) {
        this.fuelQuantity = fuelQuantity;
    }

    public double getSyrupProduced() {
        return syrupProduced;
    }

    public void setSyrupProduced(double syrupProduced) {
        this.syrupProduced = syrupProduced;
    }

    public double getBoilEfficiency() {
        return boilEfficiency;
    }

    public void setBoilEfficiency(double boilEfficiency) {
        this.boilEfficiency = boilEfficiency;
    }

    public double getCostPerLitre() {
        return costPerLitre;
    }

    public void setCostPerLitre(double costPerLitre) {
        this.costPerLitre = costPerLitre;
    }

    /**
     * Show the boil details used in the fuel type report (one line per boil).
     * This is what gets written to the report file.
     *
     * @return the boil details as a String
     * @author Nick Brown
     * @since 2026-10-30
     */
    @Override
    public String toString() {
        return "Boil Date: " + boilDate
                + ", Fuel Type: " + fuelType
                + ", Sap Volume (L): " + sapVolume
                + ", Syrup Produced (L): " + syrupProduced
                + ", Fuel Quantity: " + fuelQuantity
                + ", Boil Efficiency (%): " + boilEfficiency
                + ", Cost Per Litre: $" + costPerLitre;
    }
}
