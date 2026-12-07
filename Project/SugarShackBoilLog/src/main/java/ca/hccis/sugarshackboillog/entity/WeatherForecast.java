// WeatherForecast.java
package ca.hccis.sugarshackboillog.entity;

/**
 * Root object of the Open-Meteo forecast response.
 */
public class WeatherForecast {
    private double latitude;
    private double longitude;
    private double generationtime_ms;
    private int utc_offset_seconds;
    private String timezone;
    private String timezone_abbreviation;
    private double elevation;
    private CurrentUnits current_units;
    private CurrentWeather current;
    private DailyUnits daily_units;
    private DailyWeather daily;

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getGenerationtime_ms() { return generationtime_ms; }
    public int getUtc_offset_seconds() { return utc_offset_seconds; }
    public String getTimezone() { return timezone; }
    public String getTimezone_abbreviation() { return timezone_abbreviation; }
    public double getElevation() { return elevation; }
    public CurrentUnits getCurrent_units() { return current_units; }
    public CurrentWeather getCurrent() { return current; }
    public DailyUnits getDaily_units() { return daily_units; }
    public DailyWeather getDaily() { return daily; }
}