package ca.hccis.sugarshackboillog.graphql;

import ca.hccis.sugarshackboillog.bo.BoilLogBO;
import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GraphQL controller to view and add boil logs.  Based on the class sample
 * (SkillsAssessmentSquashTechnicalGraphQLController).  Use GraphiQL at
 * http://localhost:8080/graphiql to try the queries.
 *
 * @author Nick Brown
 * @since 2026-12-04
 */
@Controller
public class BoilLogGraphQLController {

    private final BoilLogRepository repo;

    public BoilLogGraphQLController(BoilLogRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all of the boil logs.
     *
     * @return list of boil logs
     * @author Nick Brown
     * @since 2026-12-04
     */
    @QueryMapping
    public List<BoilLog> boilLogs() {
        List<BoilLog> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    /**
     * Get one boil log.
     *
     * @param id boil id
     * @return the boil log, or null if not found
     * @author Nick Brown
     * @since 2026-12-04
     */
    @QueryMapping
    public BoilLog boilLogById(@Argument Integer id) {
        Optional<BoilLog> opt = repo.findById(id);
        return opt.orElse(null);
    }

    /**
     * Add a boil log.  The calculations are done before it is saved.
     *
     * @param input the boil values
     * @return the saved boil log
     * @author Nick Brown
     * @since 2026-12-04
     */
    @MutationMapping
    public BoilLog createBoilLog(@Argument BoilLogInput input) {
        BoilLog entity = input.toEntity();
        BoilLogBO.calculate(entity);
        return repo.save(entity);
    }
}
