package ca.hccis.sugarshackboillog.rest;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Secured version of the get all boil logs service.  Everything under
 * /apisecure is protected by SecurityConfig, so a valid JWT (Google sign-in
 * token) must be sent in the Authorization header as a bearer token.  Without a
 * valid token the response is 401.  Based on the class sample
 * (TestSecureRestController).
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@RestController
@RequestMapping("/apisecure/v1/boillogs")
public class BoilLogSecureRestController {

    private final BoilLogRepository _blr;
    private static final Logger logger = LoggerFactory.getLogger(BoilLogSecureRestController.class);

    @Autowired
    public BoilLogSecureRestController(BoilLogRepository blr) {
        _blr = blr;
    }

    /**
     * Get all of the boils.  Only available with a valid token.
     *
     * @return 200 and the list of boils as json, or 401 without a valid token
     * @author Nick Brown
     * @since 2026-12-04
     */
    @GetMapping("")
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public ResponseEntity<Iterable<BoilLog>> getAll() {
        logger.info("REST (secure) - get all boil logs");
        return ResponseEntity.ok(_blr.findAll());
    }
}
