package com.alerthub.userservice.controller;

import com.alerthub.userservice.client.EvaluationClient;
import com.alerthub.userservice.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users/evaluation")
@RequiredArgsConstructor
public class UserEvaluationController {

    private final EvaluationClient evaluationClient;
    private final AuthorizationService authorizationService;

    // 1️⃣ Count tasks by label (human-readable)
    @GetMapping("/most-label")
    public ResponseEntity<?> getMostLabel(
            @RequestParam String label,
            @RequestParam int since
    ) {
        authorizationService.require("triggerEvaluation");

        long count = evaluationClient.countByLabel(label, since);

        return ResponseEntity.ok(
                Map.of(
                        "metric", "label_task_count",
                        "label", label,
                        "sinceDays", since,
                        "value", count,
                        "unit", "tasks"
                )
        );
    }

    // 2️⃣ Label aggregation (NOT implemented yet)
    @GetMapping("/developer/{developerId}/label-aggregate")
    public ResponseEntity<?> getLabelAggregate(
            @PathVariable String developerId,
            @RequestParam int since
    ) {
        authorizationService.require("triggerEvaluation");

        return ResponseEntity.status(501).body(
                Map.of(
                        "error", "Label aggregation is not implemented yet",
                        "developerId", developerId,
                        "sinceDays", since
                )
        );
    }

    // 3️⃣ Total tasks for a developer
    @GetMapping("/developer/{developerId}/task-amount")
    public ResponseEntity<?> getTaskAmount(
            @PathVariable String developerId,
            @RequestParam int since
    ) {
        authorizationService.require("triggerEvaluation");

        long count = evaluationClient.countByDeveloper(developerId, since);

        return ResponseEntity.ok(
                Map.of(
                        "metric", "developer_task_count",
                        "developerId", developerId,
                        "sinceDays", since,
                        "value", count,
                        "unit", "tasks"
                )
        );
    }


    @GetMapping("/developer/{developerId}/productivity")
    public ResponseEntity<?> getProductivity(
            @PathVariable Long developerId,
            @RequestParam int since
    ) {
        authorizationService.require("triggerEvaluation");

        Object score = evaluationClient.getProductivity(developerId, since);

        return ResponseEntity.ok(
                Map.of(
                        "metric", "developer_productivity",
                        "developerId", developerId,
                        "sinceDays", since,
                        "value", score,
                        "unit", "score"
                )
        );
    }
}
