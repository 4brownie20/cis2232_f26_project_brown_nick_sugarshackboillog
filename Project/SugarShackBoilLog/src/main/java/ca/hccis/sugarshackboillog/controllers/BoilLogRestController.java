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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * REST controller providing JSON access to the boil log data.  Uses Spring Data
 * JPA (BoilLogRepository) and the same Spring validation and calculation used by
 * the MVC controller (BoilLogController).
 *
 * Services:
 *   GET    /api/boillogs        - get all
 *   GET    /api/boillogs/{id}   - get one
 *   POST   /api/boillogs        - add (no boilId) or update (existing boilId)
 *   DELETE /api/boillogs/{id}   - delete
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@RestController
@RequestMapping("/api/boillogs")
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
     * Add or update a boil.  A boil without a boilId is added.  A boil with a
     * boilId is an update of that boil.  The boil is validated (Spring
     * validation) and the calculations are done before it is saved.
     *
     * @param boilLog       the boil sent as json
     * @param bindingResult result of the validation
     * @return 201 and the saved boil if added, 200 and the saved boil if
     * updated, 404 if updating a boil that does not exist, or 400 and the list
     * of validation messages if the values are not valid.  A json body that can
     * not be read at all is also answered by Spring with a 400.
     * @author Nick Brown
     * @since 2026-12-04
     */
    @PostMapping("")
    public ResponseEntity<?> save(@Valid @RequestBody BoilLog boilLog, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            List<String> messages = new ArrayList<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                messages.add(error.getField() + ": " + error.getDefaultMessage());
            }
            logger.info("REST - boil log not saved, invalid values: " + messages);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(messages);
        }

        boolean isUpdate = boilLog.getBoilId() != null;
        if (isUpdate && !_blr.existsById(boilLog.getBoilId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        BoilLogBO.calculate(boilLog);
        BoilLog saved = _blr.save(boilLog);

        if (isUpdate) {
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
