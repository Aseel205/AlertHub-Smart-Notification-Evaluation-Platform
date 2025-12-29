package com.alerthub.evaluationservice.controller;

import com.alerthub.evaluationservice.dto.NotificationEvent;
import com.alerthub.evaluationservice.kafka.NotificationProducer;
import com.alerthub.evaluationservice.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluation")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final NotificationProducer notificationProducer;

    // 1️⃣ Count tasks by developer
    @GetMapping("/developer/{developerId}/count")
    public int countTasksByDeveloper(
            @PathVariable String developerId,
            @RequestParam int sinceDays
    ) {
        return evaluationService.countTasksForDeveloper(developerId, sinceDays);
    }

    // 2️⃣ Count tasks by label
    @GetMapping("/label/{label}/count")
    public int countTasksByLabel(
            @PathVariable String label,
            @RequestParam int sinceDays
    ) {
        return evaluationService.countTasksByLabel(label, sinceDays);
    }

    // 3️⃣ Count tasks by developer + label
    @GetMapping("/developer/{developerId}/label/{label}/count")
    public int countTasksByDeveloperAndLabel(
            @PathVariable String developerId,
            @PathVariable String label,
            @RequestParam int sinceDays
    ) {
        return evaluationService.countTasksForDeveloperAndLabel(
                developerId, label, sinceDays
        );
    }

    // 4️⃣ Productivity score
    @GetMapping("/developer/{developerId}/productivity")
    public double productivityScore(
            @PathVariable String developerId,
            @RequestParam int sinceDays
    ) {
        return evaluationService.productivityScore(developerId, sinceDays);
    }

    // 🔥 TEMPORARY TEST ENDPOINT (Kafka notification test)
    @PostMapping("/test-notification")
    public void testNotification() {
        notificationProducer.send(
                new NotificationEvent(
                        "EMAIL",
                        "aseelbiadse1@gmail.com",
                        "Evaluation service test notification"
                )
        );
    }

}
