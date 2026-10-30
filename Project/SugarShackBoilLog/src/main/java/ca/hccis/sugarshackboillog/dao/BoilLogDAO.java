package ca.hccis.sugarshackboillog.dao;

import ca.hccis.sugarshackboillog.entity.BoilLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * DAO class to access the BoilLog table using jdbc.
 *
 * @author Nick Brown
 * @since 2026-10-30
 */
public class BoilLogDAO {

    private static ResultSet rs;
    private static Connection conn = null;
    private static final Logger logger = LoggerFactory.getLogger(BoilLogDAO.class);

    public BoilLogDAO() {

        String propFileName = "application";
        ResourceBundle rb = ResourceBundle.getBundle(propFileName);
        String connectionString = rb.getString("spring.datasource.url");
        String userName = rb.getString("spring.datasource.username");
        String password = rb.getString("spring.datasource.password");

        try {
            conn = DriverManager.getConnection(connectionString, userName, password);
        } catch (SQLException e) {
            logger.error(e.toString());
        }

    }

    /**
     * Select all boils where the fuel type is like the fuel type entered.
     *
     * @param fuelType fuel type entered by the user (input for the query)
     * @return list of the boils found (from the output result set)
     * @since 2026-10-30
     * @author Nick Brown
     */
    public ArrayList<BoilLog> selectAllByFuelType(String fuelType) {
        ArrayList<BoilLog> boilLogs = null;
        Statement stmt = null;

        //******************************************************************
        //Create a statement object using our connection to the database.  This
        //statement object will allow us to run sql commands against the database.
        //The fuel type entered by the user is the input to the query.
        //******************************************************************
        try {

            stmt = conn.createStatement();
            String sqlStatement = "select * from BoilLog " +
                    "where fuelType like '%" + fuelType + "%'" +
                    " ORDER BY boilDate;";
            rs = stmt.executeQuery(sqlStatement);

            //******************************************************************
            //Loop through the output result set using the next method.
            //******************************************************************
            boilLogs = loadList(rs);

        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            try {
                stmt.close();
            } catch (SQLException ex) {
                System.out.println("There was an error closing");
            }
        }
        return boilLogs;
    }

    /**
     * Load the rows from the result set into a list of BoilLog objects.
     *
     * @param rs result set from the query
     * @return list of boils
     * @since 2026-10-30
     * @author Nick Brown
     */
    public ArrayList<BoilLog> loadList(ResultSet rs) throws SQLException {
        ArrayList<BoilLog> boilLogs = new ArrayList();

        while (rs.next()) {

            BoilLog boilLog = new BoilLog();
            boilLog.setBoilId(rs.getInt("boilId"));
            boilLog.setBoilDate(rs.getString("boilDate"));
            boilLog.setTapCount(rs.getInt("tapCount"));
            boilLog.setSapVolume(rs.getDouble("sapVolume"));
            boilLog.setSapBrix(rs.getDouble("sapBrix"));
            boilLog.setBoilStartTime(rs.getString("boilStartTime"));
            boilLog.setBoilEndTime(rs.getString("boilEndTime"));
            boilLog.setFuelType(rs.getString("fuelType"));
            boilLog.setFuelQuantity(rs.getDouble("fuelQuantity"));
            boilLog.setSyrupProduced(rs.getDouble("syrupProduced"));
            boilLog.setBoilEfficiency(rs.getDouble("boilEfficiency"));
            boilLog.setCostPerLitre(rs.getDouble("costPerLitre"));

            boilLogs.add(boilLog);
        }
        return boilLogs;
    }

}
