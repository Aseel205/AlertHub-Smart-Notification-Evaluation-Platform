package com.alerthub.userservice.controller;

import com.alerthub.userservice.client.ActionClient;
import com.alerthub.userservice.dto.ActionResponse;
import com.alerthub.userservice.dto.CreateActionRequest;
import com.alerthub.userservice.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users/actions")
@RequiredArgsConstructor
public class UserActionController {

    private final ActionClient actionClient;
    private final AuthorizationService authorizationService;

    /* ================= CREATE ================= */

    @PostMapping
    public ResponseEntity<ActionResponse> createAction(
            @RequestBody CreateActionRequest request
    ) {
        authorizationService.require("createAction");
        return ResponseEntity.ok(actionClient.createAction(request));
    }

    /* ================= READ ================= */

    @GetMapping
    public ResponseEntity<List<ActionResponse>> getAllActions() {
        authorizationService.require("read");
        return ResponseEntity.ok(actionClient.getAllActions());
    }

    @GetMapping("/{actionId}")
    public ResponseEntity<ActionResponse> getActionById(
            @PathVariable UUID actionId
    ) {
        authorizationService.require("read");
        return ResponseEntity.ok(actionClient.getActionById(actionId));
    }

    /* ================= UPDATE ================= */

    @PutMapping("/{actionId}")
    public ResponseEntity<ActionResponse> updateAction(
            @PathVariable UUID actionId,
            @RequestBody CreateActionRequest request
    ) {
        authorizationService.require("updateAction");
        return ResponseEntity.ok(actionClient.updateAction(actionId, request));
    }

    /* ================= DELETE ================= */

    @DeleteMapping("/{actionId}")
    public ResponseEntity<Void> deleteAction(
            @PathVariable UUID actionId
    ) {
        authorizationService.require("deleteAction");
        actionClient.deleteAction(actionId);
        return ResponseEntity.noContent().build();
    }

    /* ================= ENABLE / DISABLE ================= */

    @PutMapping("/{actionId}/enable")
    public ResponseEntity<ActionResponse> enable(
            @PathVariable UUID actionId
    ) {
        authorizationService.require("updateAction");
        return ResponseEntity.ok(actionClient.enable(actionId));
    }

    @PutMapping("/{actionId}/disable")
    public ResponseEntity<ActionResponse> disable(
            @PathVariable UUID actionId
    ) {
        authorizationService.require("updateAction");
        return ResponseEntity.ok(actionClient.disable(actionId));
    }
}
