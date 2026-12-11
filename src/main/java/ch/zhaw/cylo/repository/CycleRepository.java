package ch.zhaw.cylo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import ch.zhaw.cylo.model.Cycle;
import ch.zhaw.cylo.model.CycleState;

public interface CycleRepository extends MongoRepository<Cycle, String> {
    List<Cycle> findByUserId(String userId);

    Cycle save(Cycle cycle);

    void deleteById(String id);

    Cycle findTopByUserIdOrderByStartDateDesc(String userId);

    List<Cycle> findByCycleState(CycleState cycleState);

    Cycle findTopByUserIdAndStartDateBeforeOrderByStartDateDesc(String userId, String startDate);


}
