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
 * Controller to call the Open-Meteo api and show the sap run forecast
 *
 * @author Nick Brown
 * @since 20261207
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
     * Call the api, show the results on the console and send them to the view
     *
     * @param model
     * @return the forecast view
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