package ch.zhaw.cylo.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import ch.zhaw.cylo.model.Log;

public interface LogRepository extends MongoRepository<Log, String> {
    Log save(Log cycle); 
}

