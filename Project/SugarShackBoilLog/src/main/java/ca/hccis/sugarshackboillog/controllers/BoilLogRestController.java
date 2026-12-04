package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.bo.BoilLogBO;
import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * REST controller providing JSON access to the boil log data.  Uses Spring Data
 * JPA (BoilLogRepository) and the same Spring validation and calculation used by
 * the MVC controller (BoilLogController).  The path follows the class sample
 * (SkillsAssessmentSquashTechnicalService): /api/{Topic}Service/v1/{things}
 *
 * Services:
 *   GET    /api/BoilLogService/v1/boillogs        - get all
 *   GET    /api/BoilLogService/v1/boillogs/{id}   - get one
 *   POST   /api/BoilLogService/v1/boillogs        - add
 *   PUT    /api/BoilLogService/v1/boillogs/{id}   - update
 *   DELETE /api/BoilLogService/v1/boillogs/{id}   - delete
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@RestController
@RequestMapping("/api/BoilLogService/v1/boillogs")
public class BoilLogRestController {

    private final BoilLogRepository _blr;
    private static final Logger logger = LoggerFactory.getLogger(BoilLogRestController.class);

    @Autowired
    public BoilLogRestController(BoilLogRepository blr) {
        _blr = blr;
    }

    /**
     * Get all of the boils.
     *
     * @return 200 and the list of boils as json
     * @author Nick Brown
     * @since 2026-12-04
     */
    @GetMapping("")
    public ResponseEntity<Iterable<BoilLog>> getAll() {
        logger.info("REST - get all boil logs");
        return ResponseEntity.ok(_blr.findAll());
    }

    /**
     * Get one boil.
     *
     * @param id boil id
     * @return 200 and the boil as json, or 404 if there is no boil with that id
     * @author Nick Brown
     * @since 2026-12-04
     */
    @GetMapping("/{id}")
    public ResponseEntity<BoilLog> getOne(@PathVariable int id) {
        logger.info("REST - get boil log " + id);
        Optional<BoilLog> boilLog = _blr.findById(id);
        if (boilLog.isPresent()) {
            return ResponseEntity.ok(boilLog.get());
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Delete a boil.
     *
     * @param id boil id
     * @return 204 if deleted, or 404 if there is no boil with that id
     * @author Nick Brown
     * @since 2026-12-04
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        logger.info("REST - delete boil log " + id);
        if (!_blr.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        _blr.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Add a boil.  The boil is validated (Spring validation) and the
     * calculations are done before it is saved.  Any boilId sent is ignored so
     * that a new boil is always added.
     *
     * @param boilLog       the boil sent as json
     * @param bindingResult result of the validation
     * @return 201 and the saved boil, or 400 and the list of validation
     * messages if the values are not valid.  A json body that can not be read
     * at all is also answered by Spring with a 400.
     * @author Nick Brown
     * @since 2026-12-04
     */
    @PostMapping("")
    public ResponseEntity<?> create(@Valid @RequestBody BoilLog boilLog, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return badRequest(bindingResult);
        }

        boilLog.setBoilId(null);
        BoilLogBO.calculate(boilLog);
        BoilLog saved = _blr.save(boilLog);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Update a boil.  The boil is validated (Spring validation) and the
     * calculations are done before it is saved.
     *
     * @param id            boil id from the path
     * @param boilLog       the boil sent as json
     * @param bindingResult result of the validation
     * @return 200 and the saved boil, 404 if there is no boil with that id, or
     * 400 and the list of validation messages if the values are not valid
     * @author Nick Brown
     * @since 2026-12-04
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody BoilLog boilLog,
                                    BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return badRequest(bindingResult);
        }

        if (!_blr.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boilLog.setBoilId(id);
        BoilLogBO.calculate(boilLog);
        return ResponseEntity.ok(_blr.save(boilLog));
    }

    /**
     * Build the 400 response with a message for each invalid value.
     *
     * @param bindingResult result of the validation
     * @return 400 and the list of validation messages
     * @author Nick Brown
     * @since 2026-12-04
     */
    private ResponseEntity<List<String>> badRequest(BindingResult bindingResult) {
        List<String> messages = new ArrayList<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            messages.add(error.getField() + ": " + error.getDefaultMessage());
        }
        logger.info("REST - boil log not saved, invalid values: " + messages);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(messages);
    }
}
