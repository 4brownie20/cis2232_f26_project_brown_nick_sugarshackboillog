package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.bo.BoilLogBO;
import ca.hccis.sugarshackboillog.bo.BoilLogValidationBO;
import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller to administer the crud functionality for the boil log.  Uses
 * Spring Data JPA (BoilLogRepository), Spring validation (annotations on the
 * entity) and the business rule validation (BoilLogValidationBO).  The list
 * page can also be searched by fuel type.  Based on the
 * SkillsAssessmentSquashTechnicalController class sample (BJM).
 *
 * @author Nick Brown
 * @since 2026-11-20
 */
@Controller
@RequestMapping("/boillog")
public class BoilLogController {

    private final BoilLogRepository _blr;
    private static final Logger logger = LoggerFactory.getLogger(BoilLogController.class);

    /**
     * Constructor.  Spring supplies the repository (dependency injection).
     *
     * @param blr repository used to access the BoilLog table
     * @author Nick Brown
     * @since 2026-11-20
     */
    @Autowired
    public BoilLogController(BoilLogRepository blr) {
        _blr = blr;
    }

    /**
     * Show the list of boils.
     *
     * @param model used to send the boils to the view
     * @return list view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("")
    public String home(Model model) {
        logger.info("Running the boil log list");
        return showList(model, _blr.findAll());
    }

    /**
     * Delete a boil and go back to the list.
     *
     * @param model used to send the boils and a message to the view
     * @param id    boil id
     * @return list view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("/delete/{id}")
    public String delete(Model model, @PathVariable int id) {
        try {
            _blr.deleteById(id);
            model.addAttribute("messageSuccess", "Boil deleted");
        } catch (Exception e) {
            logger.error("Could not delete boil " + id + ": " + e.getMessage());
            model.addAttribute("messageError", "Exception deleting boil");
        }
        return showList(model, _blr.findAll());
    }

    /**
     * Page to add a new boil.
     *
     * @param model used to send an empty boil to the view
     * @return add view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("/add")
    public String add(Model model) {
        BoilLog boilLog = new BoilLog();
        model.addAttribute("boilLog", boilLog);
        return "boillog/add";
    }

    /**
     * Page to edit a boil.  Uses the same view as add.
     *
     * @param id    boil id
     * @param model used to send the boil (or a message) to the view
     * @return add view, or the list view if the boil could not be found
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {

        Optional<BoilLog> boilLog = _blr.findById(id);
        if (boilLog.isPresent()) {
            model.addAttribute("boilLog", boilLog.get());
            return "boillog/add";
        }

        model.addAttribute("messageError", "Could not load the boil");
        return showList(model, _blr.findAll());
    }

    /**
     * Submit method that processes add and edit.  Spring validation is done
     * using @Valid and then the business rules are checked
     * (BoilLogValidationBO).  If everything is valid, the calculations are
     * done, the boil is saved and the calculated details are shown to the user
     * on the list page.
     *
     * @param model         used to send the boil, errors and messages to the view
     * @param boilLog       what is being added or modified
     * @param bindingResult result of the Spring validation
     * @return add view with errors, or the list view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("/submit")
    public String submit(Model model, @Valid @ModelAttribute("boilLog") BoilLog boilLog, BindingResult bindingResult) {

        //Sprint 5 - business rule validation (beyond the Spring annotations)
        ArrayList<String> businessValidationErrors = BoilLogValidationBO.validate(boilLog);

        if (bindingResult.hasErrors() || !businessValidationErrors.isEmpty()) {
            logger.info("Boil not saved, validation errors");
            for (ObjectError error : bindingResult.getAllErrors()) {
                logger.info(error.getObjectName() + " - " + error.getDefaultMessage());
            }
            for (String error : businessValidationErrors) {
                logger.info("Business rule - " + error);
            }
            model.addAttribute("boilLog", boilLog);
            model.addAttribute("businessValidationErrors", businessValidationErrors);
            return "boillog/add";
        }

        //Calculate the boil efficiency and cost per litre before saving.
        BoilLogBO.calculate(boilLog);
        _blr.save(boilLog);

        //Show the calculated details to the user
        model.addAttribute("messageSuccess", "Boil saved for " + boilLog.getBoilDate()
                + " - Boil efficiency: " + String.format("%.2f", boilLog.getBoilEfficiency()) + "%"
                + ", Fuel cost per litre: $" + String.format("%.2f", boilLog.getCostPerLitre()));

        return showList(model, _blr.findAll());
    }

    /**
     * Search the boils by fuel type.  Uses the repository find by method
     * (findByFuelTypeContainingIgnoreCase) so a partial fuel type will match.
     * A blank search shows all of the boils.
     *
     * @param model         used to send the boils and a message to the view
     * @param boilLogSearch holds the fuel type entered on the list page
     * @return list view with the boils found
     * @author Nick Brown
     * @since 2026-12-10
     */
    @RequestMapping("/search")
    public String search(Model model, @ModelAttribute("boilLogSearch") BoilLog boilLogSearch) {

        String fuelType = boilLogSearch.getFuelType();
        if (fuelType == null) {
            fuelType = "";
        }
        fuelType = fuelType.trim();

        List<BoilLog> boilLogs = _blr.findByFuelTypeContainingIgnoreCase(fuelType);
        logger.info("Searched for fuel type '" + fuelType + "', found " + boilLogs.size());

        if (!fuelType.isEmpty()) {
            model.addAttribute("messageSuccess", boilLogs.size() + " boil(s) found for fuel type '" + fuelType + "'");
        }

        return showList(model, boilLogs);
    }

    /**
     * Put the boils on the model for the list view.  An empty boil is also
     * added since the search form on the list page needs an object to bind to.
     *
     * @param model    used to send the boils to the view
     * @param boilLogs the boils to show
     * @return list view
     * @author Nick Brown
     * @since 2026-12-10
     */
    private String showList(Model model, Iterable<BoilLog> boilLogs) {
        model.addAttribute("boilLogs", boilLogs);
        model.addAttribute("boilLogSearch", new BoilLog());
        return "boillog/list";
    }
}
