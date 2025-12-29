package com.alerthub.processorservice.repository;

import com.alerthub.processorservice.entity.PlatformInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface PlatformInformationRepository
        extends JpaRepository<PlatformInformation, Long> {

    long countByLabelAndTimestampAfter(
            String label,
            LocalDateTime timestamp
    );
}
