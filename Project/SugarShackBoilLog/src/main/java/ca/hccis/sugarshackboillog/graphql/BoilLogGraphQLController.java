package ca.hccis.sugarshackboillog.graphql;

import ca.hccis.sugarshackboillog.bo.BoilLogBO;
import ca.hccis.sugarshackboillog.bo.BoilLogValidationBO;
import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import ca.hccis.sugarshackboillog.repositories.BoilLogRepository;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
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

    /**
     * Constructor.  Spring supplies the repository (dependency injection).
     *
     * @param repo repository used to access the BoilLog table
     */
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
     * Add a boil log.  The business rules are checked (BoilLogValidationBO)
     * and the calculations are done before it is saved.
     *
     * @param input the boil values
     * @return the saved boil log
     * @throws IllegalArgumentException if a business rule is broken, the boil
     *                                  is not saved (see handleInvalidBoilLog)
     * @author Nick Brown
     * @since 2026-12-04
     */
    @MutationMapping
    public BoilLog createBoilLog(@Argument BoilLogInput input) {
        BoilLog entity = input.toEntity();

        //Sprint 5 - business rule validation
        ArrayList<String> errors = BoilLogValidationBO.validate(entity);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Boil not saved: " + String.join("; ", errors));
        }

        BoilLogBO.calculate(entity);
        return repo.save(entity);
    }

    /**
     * Turn the exception thrown for a broken business rule into a GraphQL
     * error so the messages are shown to the caller (GraphiQL) instead of a
     * general internal error.
     *
     * @param ex  the exception holding the business rule messages
     * @param env information about the field being fetched (path and location)
     * @return GraphQL error with the messages
     * @author Nick Brown
     * @since 2026-12-10
     */
    @GraphQlExceptionHandler
    public GraphQLError handleInvalidBoilLog(IllegalArgumentException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .build();
    }
}
