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

}
