package com.alerthub.logservice;

import com.alerthub.logservice.model.LogEntry;
import com.alerthub.logservice.repository.LogRepository;
import com.alerthub.logservice.service.LogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogServiceTest {

    @Mock
    private LogRepository logRepository;

    @InjectMocks
    private LogService logService;

    @Test
    void save_setsTimestampAndSaves() {

        LogEntry entry = new LogEntry();
        entry.setServiceName("email-service");
        entry.setMessage("test log");

        when(logRepository.save(any(LogEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LogEntry saved = logService.save(entry);

        assertNotNull(saved.getTimestamp());
        verify(logRepository, times(1)).save(entry);
    }
}
