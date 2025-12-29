package com.alerthub.loaderservice.repository;

import com.alerthub.loaderservice.entity.PlatformInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlatformInformationRepository
        extends JpaRepository<PlatformInformation, Long> {

    List<PlatformInformation> findByLabelAndTimestampAfter(
            String label,
            LocalDateTime timestamp
    );

    List<PlatformInformation> findByDeveloperIdAndLabelAndTimestampAfter(
            String developerId,
            String label,
            LocalDateTime timestamp
    );

    List<PlatformInformation> findByDeveloperIdAndTimestampAfter(
            String developerId,
            LocalDateTime timestamp
    );


    Optional<PlatformInformation> findTopByOrderByTimestampDesc();

}