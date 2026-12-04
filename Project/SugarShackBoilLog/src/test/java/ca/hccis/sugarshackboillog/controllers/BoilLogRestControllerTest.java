package ca.hccis.sugarshackboillog.controllers;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the boil log REST services.  The repository is mocked so no
 * database is needed.  Based on the class sample
 * (SkillsAssessmentSquashTechnicalServiceTest).
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@ExtendWith(MockitoExtension.class)
class BoilLogRestControllerTest {

    @Mock
    private BoilLogRepository repo;

    @InjectMocks
    private BoilLogRestController controller;

    @Test
    void create_calculatesAndReturnsCreatedBoilLog() {
        BoilLog input = new BoilLog();
        input.setBoilDate("2026-03-14");
        input.setTapCount(150);
        input.setSapVolume(860.0);
        input.setSapBrix(2.0);
        input.setBoilStartTime("08:30");
        input.setBoilEndTime("15:45");
        input.setFuelType("wood");
        input.setFuelQuantity(1.2);
        input.setSyrupProduced(18.0);

        when(repo.save(any(BoilLog.class))).thenAnswer(invocation -> {
            BoilLog saved = invocation.getArgument(0);
            saved.setBoilId(1);
            return saved;
        });

        BindingResult noErrors = new BeanPropertyBindingResult(input, "boilLog");
        ResponseEntity<?> response = controller.create(input, noErrors);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        BoilLog body = (BoilLog) response.getBody();
        assertEquals(1, body.getBoilId());
        assertEquals(90.0, body.getBoilEfficiency(), 0.01);
        assertEquals(10.0, body.getCostPerLitre(), 0.01);
    }

    @Test
    void getOne_unknownIdReturnsNotFound() {
        when(repo.findById(999)).thenReturn(Optional.empty());

        ResponseEntity<BoilLog> response = controller.getOne(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
