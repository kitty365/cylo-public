package ch.zhaw.cylo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import ch.zhaw.cylo.model.ArchivedTipp;
import ch.zhaw.cylo.model.CyclePhase;

@Repository
public interface ArchivedTippRepository extends MongoRepository<ArchivedTipp, String> {
    List<ArchivedTipp> findByUserIdAndCyclePhase(String userId, CyclePhase phase);
    List<ArchivedTipp> findByUserIdAndCyclePhaseAndCategory(String userId, CyclePhase phase, String category);

}
