package com.alerthub.actionservice.service;

import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.repository.ActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActionService {

    private final ActionRepository actionRepository;

    public Action create(Action action) {
        if (action.getCreateDate() == null) {
            action.setCreateDate(LocalDate.now());
        }
        action.setLastUpdate(LocalDateTime.now());
        return actionRepository.save(action);
    }

    public Action update(UUID id, Action updated) {
        Action action = getById(id);

        action.setName(updated.getName());
        action.setCondition(updated.getCondition());
        action.setRunOnTime(updated.getRunOnTime());
        action.setRunOnDay(updated.getRunOnDay());
        action.setMessage(updated.getMessage());
        action.setTo(updated.getTo());
        action.setActionType(updated.getActionType());
        action.setLastUpdate(LocalDateTime.now());

        return actionRepository.save(action);
    }

    public void delete(UUID id) {
        Action action = getById(id);
        action.setDeleted(true);
        action.setLastUpdate(LocalDateTime.now());
        actionRepository.save(action);
    }

    public Action enable(UUID id) {
        Action action = getById(id);
        action.setEnabled(true);
        action.setLastUpdate(LocalDateTime.now());
        return actionRepository.save(action);
    }

    public Action disable(UUID id) {
        Action action = getById(id);
        action.setEnabled(false);
        action.setLastUpdate(LocalDateTime.now());
        return actionRepository.save(action);
    }

    public Action getById(UUID id) {
        return actionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
    }

    public List<Action> getAll() {
        return actionRepository.findAll()
                .stream()
                .filter(a -> !a.isDeleted())
                .toList();
    }
}
