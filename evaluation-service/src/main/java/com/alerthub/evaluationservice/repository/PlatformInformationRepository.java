package com.alerthub.evaluationservice.repository;

import com.alerthub.evaluationservice.entity.PlatformInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PlatformInformationRepository
        extends JpaRepository<PlatformInformation, Long> {

    // =====================================================
    // Used by: countTasksForDeveloper
    // =====================================================
    List<PlatformInformation> findByDeveloperIdAndTimestampAfter(
            String developerId,
            LocalDateTime since
    );

    // =====================================================
    // Used by: countTasksByLabel
    // =====================================================
    List<PlatformInformation> findByLabelAndTimestampAfter(
            String label,
            LocalDateTime since
    );

    // =====================================================
    // Used by: countTasksForDeveloperAndLabel
    // =====================================================
    List<PlatformInformation> findByDeveloperIdAndLabelAndTimestampAfter(
            String developerId,
            String label,
            LocalDateTime since
    );
}
