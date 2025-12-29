package com.alerthub.actionservice;

import com.alerthub.actionservice.entity.Action;
import com.alerthub.actionservice.repository.ActionRepository;
import com.alerthub.actionservice.service.ActionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionServiceTest {

    @Mock
    private ActionRepository actionRepository;

    @InjectMocks
    private ActionService actionService;

    private UUID actionId;
    private Action action;

    @BeforeEach
    void setup() {
        actionId = UUID.randomUUID();
        action = new Action();
        action.setId(actionId);
        action.setDeleted(false);
        action.setEnabled(true);
    }

    @Test
    void create_setsDefaults() {

        when(actionRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Action created = actionService.create(action);

        assertTrue(created.isEnabled());
        assertFalse(created.isDeleted());
        assertEquals(LocalDate.now(), created.getCreateDate());
        assertNotNull(created.getLastUpdate());
    }

    @Test
    void update_updatesFields() {

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Action updated = new Action();
        updated.setName("New Name");
        updated.setMessage("Message");

        Action result = actionService.update(actionId, updated);

        assertEquals("New Name", result.getName());
        assertEquals("Message", result.getMessage());
        assertNotNull(result.getLastUpdate());
    }

    @Test
    void delete_marksAsDeleted() {

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.of(action));

        actionService.delete(actionId);

        assertTrue(action.isDeleted());
        verify(actionRepository).save(action);
    }

    @Test
    void enable_setsEnabledTrue() {

        action.setEnabled(false);

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any()))
                .thenReturn(action);

        Action result = actionService.enable(actionId);

        assertTrue(result.isEnabled());
    }

    @Test
    void disable_setsEnabledFalse() {

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.of(action));
        when(actionRepository.save(any()))
                .thenReturn(action);

        Action result = actionService.disable(actionId);

        assertFalse(result.isEnabled());
    }

    @Test
    void getById_success() {

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.of(action));

        Action result = actionService.getById(actionId);

        assertEquals(actionId, result.getId());
    }

    @Test
    void getById_notFound_throws() {

        when(actionRepository.findById(actionId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> actionService.getById(actionId));
    }

    @Test
    void getAll_filtersDeleted() {

        Action active = new Action();
        active.setDeleted(false);

        Action deleted = new Action();
        deleted.setDeleted(true);

        when(actionRepository.findAll())
                .thenReturn(List.of(active, deleted));

        List<Action> result = actionService.getAll();

        assertEquals(1, result.size());
        assertFalse(result.get(0).isDeleted());
    }
}
