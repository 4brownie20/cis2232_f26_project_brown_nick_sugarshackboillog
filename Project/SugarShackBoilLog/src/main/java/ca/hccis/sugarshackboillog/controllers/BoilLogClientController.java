package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.util.CisUtilityNetwork;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;

/**
 * Client application used to test the boil log REST services.  The services
 * are called over http (CisUtilityNetwork) and the json that comes back is
 * converted to boil logs (Gson) and shown to the user.  Based on the class
 * sample (PirateController), which calls a service in the same way.
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@Controller
@RequestMapping("/boillogclient")
public class BoilLogClientController {

    private static final Logger logger = LoggerFactory.getLogger(BoilLogClientController.class);

    //Address of the boil log REST service
    public static final String SERVICE_URL = "http://localhost:8080/api/BoilLogService/v1/boillogs";

    /**
     * Call the get all service and show the boil logs.
     *
     * @param model
     * @return client view
     * @author Nick Brown
     * @since 2026-12-04
     */
    @RequestMapping("")
    public String getAll(Model model) {
        logger.info("Client - calling the get all service");

        String json = CisUtilityNetwork.connectToApi(SERVICE_URL);

        if (json == null) {
            model.addAttribute("messageError", "Could not get the boils from the service");
            model.addAttribute("boilLogs", List.of());
        } else {
            BoilLog[] boilLogs = new Gson().fromJson(json, BoilLog[].class);
            model.addAttribute("boilLogs", Arrays.asList(boilLogs));
            model.addAttribute("messageSuccess", "Service returned " + boilLogs.length + " boils");
        }
        return "boillogclient/client";
    }

    /**
     * Call the get one service and show the boil log.
     *
     * @param id    boil id entered by the user
     * @param model
     * @return client view
     * @author Nick Brown
     * @since 2026-12-04
     */
    @RequestMapping("/one")
    public String getOne(@RequestParam int id, Model model) {
        logger.info("Client - calling the get one service for " + id);

        String json = CisUtilityNetwork.connectToApi(SERVICE_URL + "/" + id);

        if (json == null) {
            model.addAttribute("messageError", "Boil " + id + " was not found by the service");
            model.addAttribute("boilLogs", List.of());
        } else {
            BoilLog boilLog = new Gson().fromJson(json, BoilLog.class);
            model.addAttribute("boilLogs", List.of(boilLog));
            model.addAttribute("messageSuccess", "Service returned boil " + id);
        }
        return "boillogclient/client";
    }
}
