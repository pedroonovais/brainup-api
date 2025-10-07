package com.brainup.controller;

import com.brainup.dto.PlayerPayload;
import com.brainup.dto.StartRequest;
import com.brainup.dto.StartResponse;
import com.brainup.model.Player;
import com.brainup.repository.QuizRepository;
import com.brainup.sse.AdminSseRegistry;
import com.brainup.sse.SseRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping
@CrossOrigin // opcional para testes no navegador
public class StartController {

    private final QuizRepository quizRepository;
    private final SseRegistry sseRegistry;
    private final AdminSseRegistry adminSseRegistry;

    public StartController(QuizRepository quizRepository,
            SseRegistry sseRegistry,
            AdminSseRegistry adminSseRegistry) {
        this.quizRepository = quizRepository;
        this.sseRegistry = sseRegistry;
        this.adminSseRegistry = adminSseRegistry;
    }

    /**
     * POST /start
     * Body: { "playerName": "Alice" }
     * Returns: { "playerName": "Alice", "playerId": "uuid" }
     */
    @PostMapping("/start")
    public ResponseEntity<StartResponse> start(@RequestBody StartRequest request) {
        if (request == null || request.playerName() == null || request.playerName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        // pega qualquer quiz existente (ou troque para receber quizId no body)
        UUID quizId = quizRepository.anyQuizId();
        if (quizId == null)
            throw new NoSuchElementException("Nenhum quiz encontrado para iniciar.");

        // cria o player e adiciona ao quiz
        Player player = Player.builder()
                .name(request.playerName())
                .score(0)
                .active(true)
                .build();
        quizRepository.addPlayer(quizId, player);

        // snapshot imutável do player para eventos SSE (thread-safe)
        PlayerPayload payload = PlayerPayload.from(player);

        // cria e ARMAZENA o SseEmitter do player (com handlers de remoção internos)
        sseRegistry.setPayload(player.getId(), payload);

        // notifica o painel admin que um jogador entrou
        adminSseRegistry.broadcast("player.joined", payload);

        // retorna o JSON exigido
        StartResponse resp = new StartResponse(player.getName(), player.getId());
        return ResponseEntity.ok(resp);
    }
}
