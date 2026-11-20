package ca.hccis.sugarshackboillog.repositories;

import ca.hccis.sugarshackboillog.jpa.entity.BoilLog;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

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

}
