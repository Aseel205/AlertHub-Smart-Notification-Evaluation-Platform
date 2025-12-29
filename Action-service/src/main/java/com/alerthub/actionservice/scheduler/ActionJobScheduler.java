package com.alerthub.actionservice.scheduler;

import com.alerthub.actionservice.dto.ActionJobDto;
import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.enums.RunDay;
import com.alerthub.actionservice.kafka.JobsKafkaProducer;
import com.alerthub.actionservice.repository.ActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActionJobScheduler {

    private final ActionRepository actionRepository;
    private final JobsKafkaProducer jobsKafkaProducer;

    // Runs every 30 minutes
    @Scheduled(cron = "0 */01 * * * *")
    public void runScheduler() {

        LocalTime now = LocalTime.now()
                .withSecond(0)
                .withNano(0);

        RunDay today = mapDay(LocalDate.now().getDayOfWeek());

        log.info("Scheduler triggered | time={} | day={}", now, today);

        List<Action> actions = actionRepository.findAll().stream()
                .filter(Action::isEnabled)
                .filter(a -> !a.isDeleted())
                .filter(a -> a.getRunOnTime().equals(now))
                .filter(a -> a.getRunOnDay() == RunDay.ALL || a.getRunOnDay() == today)
                .toList();

        actions.forEach(this::publish);
    }

    private void publish(Action action) {

        ActionJobDto job = ActionJobDto.builder()
                .actionId(action.getId())
                .actionType(action.getActionType().name())
                .to(action.getTo())
                .message(action.getMessage())
                .condition(parseCondition(action.getCondition())) // List<List<Long>>
                .build();

        jobsKafkaProducer.send(job);
    }

    private RunDay mapDay(DayOfWeek day) {
        return RunDay.valueOf(day.name());
    }


    private List<List<Long>> parseCondition(String condition) {

        if (condition == null || condition.isBlank()) {
            return List.of();
        }

        // Remove outer brackets [[ ]]
        String cleaned = condition.trim();
        cleaned = cleaned.substring(2, cleaned.length() - 2);

        return Arrays.stream(cleaned.split("\\],\\["))
                .map(group ->
                        Arrays.stream(group.split(","))
                                .map(String::trim)
                                .map(Long::valueOf)
                                .toList()
                )
                .toList();
    }
}
