package com.alerthub.actionservice.repository;

import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.enums.RunDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface ActionRepository extends JpaRepository<Action, UUID> {

    List<Action> findByIsEnabledTrueAndIsDeletedFalseAndRunOnTimeAndRunOnDay(
            LocalTime runOnTime,
            RunDay runOnDay
    );

    List<Action> findByIsEnabledTrueAndIsDeletedFalseAndRunOnTimeAndRunOnDayOrRunOnDay(
            LocalTime runOnTime,
            RunDay specificDay,
            RunDay allDay
    );
}
