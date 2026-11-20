package ca.hccis.sugarshackboillog.jpa.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

/**
 * JPA entity for the BoilLog table.  Used by Spring Data JPA (BoilLogRepository)
 * for the crud functionality.  Validation annotations are used by Spring
 * validation when an add or edit is submitted.
 *
 * Note the wrapper classes (Integer/Double) are used so that an empty field on
 * the form will be null and caught by the @NotNull validation.
 *
 * @author Nick Brown
 * @since 2026-11-20
 */
@Entity
@Table(name = "BoilLog")
public class BoilLog {

    public BoilLog() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "boilId", nullable = false)
    private Integer boilId;

    @Size(min = 1, max = 10)
    @NotNull
    @Column(name = "boilDate", nullable = false, length = 10)
    private String boilDate;

    @NotNull
    @Column(name = "tapCount", nullable = false)
    private Integer tapCount;

    @NotNull
    @Column(name = "sapVolume", nullable = false)
    private Double sapVolume;

    @NotNull
    @Column(name = "sapBrix", nullable = false)
    private Double sapBrix;

    @Size(min = 1, max = 5)
    @NotNull
    @Column(name = "boilStartTime", nullable = false, length = 5)
    private String boilStartTime;

    @Size(min = 1, max = 5)
    @NotNull
    @Column(name = "boilEndTime", nullable = false, length = 5)
    private String boilEndTime;

    @Size(min = 1, max = 10)
    @NotNull
    @Column(name = "fuelType", nullable = false, length = 10)
    private String fuelType;

    @NotNull
    @Column(name = "fuelQuantity", nullable = false)
    private Double fuelQuantity;

    @NotNull
    @Column(name = "syrupProduced", nullable = false)
    private Double syrupProduced;

    //Calculated when the add/edit is submitted (BoilLogBO.calculate)
    @Column(name = "boilEfficiency")
    private Double boilEfficiency;

    //Calculated when the add/edit is submitted (BoilLogBO.calculate)
    @Column(name = "costPerLitre")
    private Double costPerLitre;

    public Integer getBoilId() {
        return boilId;
    }

    public void setBoilId(Integer boilId) {
        this.boilId = boilId;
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

    public Double getBoilEfficiency() {
        return boilEfficiency;
    }

    public void setBoilEfficiency(Double boilEfficiency) {
        this.boilEfficiency = boilEfficiency;
    }

    public Double getCostPerLitre() {
        return costPerLitre;
    }

    public void setCostPerLitre(Double costPerLitre) {
        this.costPerLitre = costPerLitre;
    }

    @Override
    public String toString() {
        return "BoilLog\n" +
                "    boilId         = " + boilId + ",\n" +
                "    boilDate       = '" + boilDate + "',\n" +
                "    tapCount       = " + tapCount + ",\n" +
                "    sapVolume      = " + sapVolume + ",\n" +
                "    sapBrix        = " + sapBrix + ",\n" +
                "    boilStartTime  = '" + boilStartTime + "',\n" +
                "    boilEndTime    = '" + boilEndTime + "',\n" +
                "    fuelType       = '" + fuelType + "',\n" +
                "    fuelQuantity   = " + fuelQuantity + ",\n" +
                "    syrupProduced  = " + syrupProduced + ",\n" +
                "    boilEfficiency = " + boilEfficiency + ",\n" +
                "    costPerLitre   = " + costPerLitre + "\n";
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BoilLog)) return false;
        BoilLog that = (BoilLog) o;
        return Objects.equals(getBoilId(), that.getBoilId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getBoilId());
    }
}
