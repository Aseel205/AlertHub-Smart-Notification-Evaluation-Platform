package com.alerthub.logservice.controller;

import com.alerthub.logservice.model.LogEntry;
import com.alerthub.logservice.service.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@Slf4j
public class LogController {

    private final LogService logService;

    @PostMapping
    public ResponseEntity<LogEntry> save(@RequestBody LogEntry entry) {

        // ✅ THIS LOG PROVES THE REQUEST ARRIVED
        log.info(
                "Log received from service={} level={} message={}",
                entry.getServiceName(),
                entry.getLogLevel(),
                entry.getMessage()
        );

        LogEntry saved = logService.save(entry);

        log.info("Log saved to MongoDB with id={}", saved.getId());

        return ResponseEntity.ok(saved);
    }
}
