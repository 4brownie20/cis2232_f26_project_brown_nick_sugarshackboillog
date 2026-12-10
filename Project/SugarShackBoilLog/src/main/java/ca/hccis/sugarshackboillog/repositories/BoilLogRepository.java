package ca.hccis.sugarshackboillog.repositories;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the BoilLog table.  CrudRepository provides
 * findAll, findById, save and deleteById which are used for the crud
 * functionality.
 *
 * @author Nick Brown
 * @since 2026-11-20
 */
@Repository
public interface BoilLogRepository extends CrudRepository<BoilLog, Integer> {

    /**
     * Use Spring Data JPA functionality to find the boils where the fuel type
     * contains the text entered, ignoring upper and lower case.  Spring Data
     * builds the query from the method name, so no SQL is needed.  Used by the
     * search on the boil log list page.
     *
     * @param fuelType the full or partial fuel type to find (ie. "wo" finds wood)
     * @return list of boils with a matching fuel type
     * @author Nick Brown
     * @since 2026-12-10
     */
    List<BoilLog> findByFuelTypeContainingIgnoreCase(String fuelType);

}
