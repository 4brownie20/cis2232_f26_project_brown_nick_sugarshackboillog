// DailyWeather.java
package ca.hccis.sugarshackboillog.entity;

import java.util.List;

public class DailyWeather {
    private List<String> time;
    private List<Double> temperature_2m_max;
    private List<Double> temperature_2m_min;

    public List<String> getTime() { return time; }
    public List<Double> getTemperature_2m_max() { return temperature_2m_max; }
    public List<Double> getTemperature_2m_min() { return temperature_2m_min; }
}