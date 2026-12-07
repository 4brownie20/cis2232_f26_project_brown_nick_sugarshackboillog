// CurrentWeather.java
package ca.hccis.sugarshackboillog.entity;

public class CurrentWeather {
    private String time;
    private int interval;
    private double temperature_2m;
    private double wind_speed_10m;

    public String getTime() { return time; }
    public int getInterval() { return interval; }
    public double getTemperature_2m() { return temperature_2m; }
    public double getWind_speed_10m() { return wind_speed_10m; }
}