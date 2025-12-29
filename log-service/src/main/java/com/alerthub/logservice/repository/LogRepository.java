package com.alerthub.logservice.repository;
import com.alerthub.logservice.model.LogEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LogRepository extends MongoRepository<LogEntry, String> {
    // for now we use only the built-in CRUD methods
}
