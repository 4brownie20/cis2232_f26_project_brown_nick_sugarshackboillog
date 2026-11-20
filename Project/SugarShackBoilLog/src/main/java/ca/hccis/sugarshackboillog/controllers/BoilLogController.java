package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.bo.BoilLogBO;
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
import java.util.Optional;

/**
 * Controller to administer the crud functionality for the boil log.  Uses
 * Spring Data JPA (BoilLogRepository) and Spring validation.  Based on the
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

    @Autowired
    public BoilLogController(BoilLogRepository blr) {
        _blr = blr;
    }

    /**
     * Show the list of boils.
     *
     * @param model
     * @return list view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("")
    public String home(Model model) {
        logger.info("Running the boil log list");
        Iterable<BoilLog> boilLogs = _blr.findAll();
        model.addAttribute("boilLogs", boilLogs);
        return "boillog/list";
    }

    /**
     * Delete a boil and go back to the list.
     *
     * @param model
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
            model.addAttribute("messageError", "Exception deleting boil");
        }
        Iterable<BoilLog> boilLogs = _blr.findAll();
        model.addAttribute("boilLogs", boilLogs);
        return "boillog/list";
    }

    /**
     * Page to add a new boil.
     *
     * @param model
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
     * @param model
     * @return add view, or the list if the boil could not be found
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
        Iterable<BoilLog> boilLogs = _blr.findAll();
        model.addAttribute("boilLogs", boilLogs);
        return "boillog/list";
    }

    /**
     * Submit method that processes add and edit.  Spring validation is done
     * using @Valid.  If valid, the calculations are done, the boil is saved and
     * the calculated details are shown to the user on the list page.
     *
     * @param model
     * @param boilLog       what is being added or modified
     * @param bindingResult result of the validation
     * @return add view with errors, or the list view
     * @author Nick Brown
     * @since 2026-11-20
     */
    @RequestMapping("/submit")
    public String submit(Model model, @Valid @ModelAttribute("boilLog") BoilLog boilLog, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            System.out.println("--------------------------------------------");
            System.out.println("Validation error - Nick Brown");
            for (ObjectError error : bindingResult.getAllErrors()) {
                System.out.println(error.getObjectName() + "-" + error.toString() + "-" + error.getDefaultMessage());
            }
            System.out.println("--------------------------------------------");
            model.addAttribute("boilLog", boilLog);
            return "boillog/add";
        }

        //Calculate the boil efficiency and cost per litre before saving.
        BoilLogBO.calculate(boilLog);
        _blr.save(boilLog);

        //Show the calculated details to the user
        model.addAttribute("messageSuccess", "Boil saved for " + boilLog.getBoilDate()
                + " - Boil efficiency: " + String.format("%.2f", boilLog.getBoilEfficiency()) + "%"
                + ", Fuel cost per litre: $" + String.format("%.2f", boilLog.getCostPerLitre()));

        Iterable<BoilLog> boilLogs = _blr.findAll();
        model.addAttribute("boilLogs", boilLogs);
        return "boillog/list";
    }
}
