package com.alerthub.logservice.service;

import com.alerthub.logservice.model.LogEntry;
import com.alerthub.logservice.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogService {

    private final LogRepository logRepository;

    public LogEntry save(LogEntry entry) {
        entry.setTimestamp(LocalDateTime.now());
        return logRepository.save(entry);
    }
}
