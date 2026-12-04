package ca.hccis.sugarshackboillog.graphql;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;

/**
 * Input values for adding a boil log using GraphQL.  Matches BoilLogInput in
 * boillog.graphqls.  Based on the class sample
 * (SkillsAssessmentSquashTechnicalInput).  Getters and setters are used so that
 * Spring GraphQL can fill in the values when the mutation is run.
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
public class BoilLogInput {

    private String boilDate;
    private Integer tapCount;
    private Double sapVolume;
    private Double sapBrix;
    private String boilStartTime;
    private String boilEndTime;
    private String fuelType;
    private Double fuelQuantity;
    private Double syrupProduced;

    public BoilLogInput() {
    }

    public String getBoilDate() {
        return boilDate;
    }

    public void setBoilDate(String boilDate) {
        this.boilDate = boilDate;
    }

    public Integer getTapCount() {
        return tapCount;
    }

    public void setTapCount(Integer tapCount) {
        this.tapCount = tapCount;
    }

    public Double getSapVolume() {
        return sapVolume;
    }

    public void setSapVolume(Double sapVolume) {
        this.sapVolume = sapVolume;
    }

    public Double getSapBrix() {
        return sapBrix;
    }

    public void setSapBrix(Double sapBrix) {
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

    public Double getFuelQuantity() {
        return fuelQuantity;
    }

    public void setFuelQuantity(Double fuelQuantity) {
        this.fuelQuantity = fuelQuantity;
    }

    public Double getSyrupProduced() {
        return syrupProduced;
    }

    public void setSyrupProduced(Double syrupProduced) {
        this.syrupProduced = syrupProduced;
    }

    /**
     * Convert the input to the jpa entity.  The boil efficiency and cost per
     * litre are calculated (BoilLogBO) before the boil is saved.
     *
     * @return the jpa entity
     * @author Nick Brown
     * @since 2026-12-04
     */
    public BoilLog toEntity() {
        BoilLog e = new BoilLog();
        e.setBoilDate(this.boilDate);
        e.setTapCount(this.tapCount);
        e.setSapVolume(this.sapVolume);
        e.setSapBrix(this.sapBrix);
        e.setBoilStartTime(this.boilStartTime);
        e.setBoilEndTime(this.boilEndTime);
        e.setFuelType(this.fuelType);
        e.setFuelQuantity(this.fuelQuantity);
        e.setSyrupProduced(this.syrupProduced);
        return e;
    }
}
