package com.alerthub.actionservice.controller;

import com.alerthub.actionservice.dto.ActionResponse;
import com.alerthub.actionservice.dto.CreateActionRequest;
import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.enums.ActionType;
import com.alerthub.actionservice.enums.RunDay;
import com.alerthub.actionservice.service.ActionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;
    private final ObjectMapper objectMapper;

    /* ================= CREATE ================= */

    @PostMapping
    public ActionResponse create(@RequestBody CreateActionRequest request) {
        try {
            Action action = Action.builder()
                    .ownerId("SYSTEM")
                    .name(request.name())
                    .condition(objectMapper.writeValueAsString(request.condition()))
                    .actionType(ActionType.valueOf(request.actionType().toUpperCase()))
                    .runOnTime(LocalTime.parse(request.runOnTime()))
                    .runOnDay(RunDay.valueOf(request.runOnDay().toUpperCase()))
                    .message(request.message())
                    .to(request.to())
                    .isEnabled(request.isEnabled())
                    .isDeleted(false)
                    .createDate(LocalDate.now())
                    .lastUpdate(LocalDateTime.now())
                    .build();

            return toResponse(actionService.create(action));

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Invalid condition format", e);
        }
    }

    /* ================= UPDATE ================= */

    @PutMapping("/{id}")
    public ActionResponse update(
            @PathVariable UUID id,
            @RequestBody CreateActionRequest request
    ) {
        try {
            Action action = actionService.getById(id);

            action.setName(request.name());
            action.setCondition(objectMapper.writeValueAsString(request.condition()));
            action.setActionType(ActionType.valueOf(request.actionType().toUpperCase()));
            action.setRunOnTime(LocalTime.parse(request.runOnTime()));
            action.setRunOnDay(RunDay.valueOf(request.runOnDay().toUpperCase()));
            action.setMessage(request.message());
            action.setTo(request.to());
            action.setEnabled(request.isEnabled());
            action.setLastUpdate(LocalDateTime.now());

            return toResponse(actionService.update(id, action));

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Invalid condition format", e);
        }
    }

    /* ================= DELETE ================= */

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        actionService.delete(id);
    }

    /* ================= ENABLE / DISABLE ================= */

    @PutMapping("/{id}/enable")
    public ActionResponse enable(@PathVariable UUID id) {
        return toResponse(actionService.enable(id));
    }

    @PutMapping("/{id}/disable")
    public ActionResponse disable(@PathVariable UUID id) {
        return toResponse(actionService.disable(id));
    }

    /* ================= READ ================= */

    @GetMapping("/{id}")
    public ActionResponse getById(@PathVariable UUID id) {
        return toResponse(actionService.getById(id));
    }

    @GetMapping
    public List<ActionResponse> getAll() {
        return actionService.getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /* ================= MAPPER ================= */

    private ActionResponse toResponse(Action a) {
        return new ActionResponse(
                a.getId(),
                a.getOwnerId(),
                a.getName(),
                a.getActionType().name(),
                a.isEnabled(),
                a.isDeleted(),
                a.getLastRun()
        );
    }
}
