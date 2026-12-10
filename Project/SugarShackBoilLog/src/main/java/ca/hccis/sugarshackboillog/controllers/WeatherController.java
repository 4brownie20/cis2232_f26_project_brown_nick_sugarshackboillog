package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.entity.WeatherForecast;
import ca.hccis.sugarshackboillog.util.CisUtilityNetwork;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller to call the Open-Meteo web service (api) and show the sap run
 * forecast.  The json returned is converted to a WeatherForecast object using
 * Gson, all of the attributes are written to the console and the forecast is
 * shown on the weather/forecast view.  A sap run is forecast for a day when the
 * low is below 0 and the high is above 0 (Assignment 4).
 *
 * @author Nick Brown
 * @since 2026-12-07
 */
@Controller
@RequestMapping("/weather")
public class WeatherController {

    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);

    private static final String API_URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=46.24&longitude=-63.13"
            + "&current=temperature_2m,wind_speed_10m"
            + "&daily=temperature_2m_max,temperature_2m_min"
            + "&timezone=America/Halifax";

    /**
     * Call the api, show the results on the console and send them to the view.
     * If the api can not be reached the forecast is null and the view shows
     * a message.
     *
     * @param model used to send the forecast to the view
     * @return the forecast view
     * @author Nick Brown
     * @since 2026-12-07
     */
    @RequestMapping("")
    public String home(Model model) {

        WeatherForecast forecast = null;
        try {
            String result = CisUtilityNetwork.connectToApi(API_URL);
            System.out.println("Weather api result:" + result);

            Gson gson = new Gson();
            forecast = gson.fromJson(result, WeatherForecast.class);
            printToConsole(forecast);
        } catch (Exception e) {
            logger.error("Error calling weather api: " + e.getMessage());
        }

        model.addAttribute("forecast", forecast);
        return "weather/forecast";
    }

    /**
     * Display all of the attributes returned by the service to the console.
     *
     * @param forecast the object created from the json
     * @author Nick Brown
     * @since 2026-12-07
     */
    private void printToConsole(WeatherForecast forecast) {
        System.out.println("---- Sap Run Forecast ----");
        System.out.println("Latitude: " + forecast.getLatitude());
        System.out.println("Longitude: " + forecast.getLongitude());
        System.out.println("Generation time (ms): " + forecast.getGenerationtime_ms());
        System.out.println("UTC offset (seconds): " + forecast.getUtc_offset_seconds());
        System.out.println("Timezone: " + forecast.getTimezone() + " (" + forecast.getTimezone_abbreviation() + ")");
        System.out.println("Elevation: " + forecast.getElevation());

        System.out.println("-- Current --");
        System.out.println("Time: " + forecast.getCurrent().getTime());
        System.out.println("Interval: " + forecast.getCurrent().getInterval() + " " + forecast.getCurrent_units().getInterval());
        System.out.println("Temperature: " + forecast.getCurrent().getTemperature_2m() + " " + forecast.getCurrent_units().getTemperature_2m());
        System.out.println("Wind speed: " + forecast.getCurrent().getWind_speed_10m() + " " + forecast.getCurrent_units().getWind_speed_10m());

        System.out.println("-- Daily (" + forecast.getDaily_units().getTemperature_2m_max() + ") --");
        for (int i = 0; i < forecast.getDaily().getTime().size(); i++) {
            double max = forecast.getDaily().getTemperature_2m_max().get(i);
            double min = forecast.getDaily().getTemperature_2m_min().get(i);
            String sapRun = (min < 0 && max > 0) ? "SAP RUN" : "no run";
            System.out.println(forecast.getDaily().getTime().get(i) + "  max " + max + "  min " + min + "  " + sapRun);
        }
    }
}