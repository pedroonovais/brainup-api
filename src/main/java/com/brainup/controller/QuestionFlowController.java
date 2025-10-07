// src/main/java/com/brainup/controller/QuestionFlowController.java
package com.brainup.controller;

import com.brainup.dto.ChangeQuestionRequest;
import com.brainup.dto.ChangeQuestionResponse;
import com.brainup.service.GameStateService;
import com.brainup.sse.AdminSseRegistry;
import com.brainup.sse.SseRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class QuestionFlowController {

    private final GameStateService gameState;
    private final AdminSseRegistry adminSseRegistry;
    private final SseRegistry sseRegistry;

    public QuestionFlowController(
            GameStateService gameState,
            AdminSseRegistry adminSseRegistry,
            SseRegistry sseRegistry) {
        this.gameState = gameState;
        this.adminSseRegistry = adminSseRegistry;
        this.sseRegistry = sseRegistry;
    }

    @PostMapping("/api/change-question")
    public ResponseEntity<ChangeQuestionResponse> change(@RequestBody ChangeQuestionRequest req) {
        int q = req.questionNumber();
        if (q < 1 || q > 10)
            return ResponseEntity.badRequest().build();

        gameState.setCurrentQuestion(q);
        var payload = new ChangeQuestionResponse(q, "ok");

        adminSseRegistry.broadcast("question.changed", payload);
        sseRegistry.broadcastToAllPlayers("question.changed", payload);

        return ResponseEntity.ok(payload);
    }
}
