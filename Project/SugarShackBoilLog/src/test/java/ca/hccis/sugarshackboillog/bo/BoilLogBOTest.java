package ca.hccis.sugarshackboillog.bo;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the boil log calculations (boil efficiency and fuel cost per
 * litre).
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
class BoilLogBOTest {

    @Test
    void calculateBoilEfficiency_ruleOf86() {
        // Brix 2.0 -> 43 litres of sap per litre of syrup.  860 L of sap should
        // make 20 L of syrup, so 18 L produced is 90%.
        BoilLog boilLog = new BoilLog();
        boilLog.setSapBrix(2.0);
        boilLog.setSapVolume(860.0);
        boilLog.setSyrupProduced(18.0);

        double actual = BoilLogBO.calculateBoilEfficiency(boilLog);

        Assertions.assertEquals(90.0, actual, 0.01);
    }

    @Test
    void calculateCostPerLitre_wood() {
        // 1.2 cords at $150.00 = $180.00 of fuel for 18 L of syrup = $10.00 per litre
        BoilLog boilLog = new BoilLog();
        boilLog.setFuelType("wood");
        boilLog.setFuelQuantity(1.2);
        boilLog.setSyrupProduced(18.0);

        double actual = BoilLogBO.calculateCostPerLitre(boilLog);

        Assertions.assertEquals(10.0, actual, 0.01);
    }
}
