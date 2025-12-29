package com.alerthub.loaderservice.scheduler;

import com.alerthub.loaderservice.service.LoaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoaderScheduler {

    private final LoaderService loaderService;

    // ⏱ Runs every 30 minutes
    @Scheduled(cron = "0 */30 * * * *")
    public void runScheduledLoader() {

        log.info("⏱ Scheduled loader execution started");

        try {
            loaderService.loadAllPlatforms();
            log.info("✅ Scheduled loader execution finished");
        } catch (Exception e) {
            log.error("❌ Scheduled loader execution failed", e);
        }
    }
}
