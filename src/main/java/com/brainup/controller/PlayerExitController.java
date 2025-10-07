package com.brainup.controller;

import com.brainup.dto.PlayerPayload;
import com.brainup.model.Player;
import com.brainup.model.Quiz;
import com.brainup.repository.QuizRepository;
import com.brainup.sse.AdminSseRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/players")
@CrossOrigin // opcional
public class PlayerExitController {

    private final QuizRepository quizRepository;
    private final AdminSseRegistry adminSseRegistry;

    public PlayerExitController(QuizRepository quizRepository,
                                AdminSseRegistry adminSseRegistry) {
        this.quizRepository = quizRepository;
        this.adminSseRegistry = adminSseRegistry;
    }

    /**
     * POST /players/{playerId}/exit
     * Marca o player como inativo e envia evento "player.exited" ao admin com o payload do player.
     * Respostas:
     *  - 204 No Content (sucesso, sem body)
     *  - 404 Not Found (player não encontrado)
     */
    @PostMapping("/{playerId}/exit")
    public ResponseEntity<Void> exit(@PathVariable UUID playerId) {
        // 1) encontra o quiz que contém o jogador
        Quiz quiz = quizRepository.findAll().stream()
                .filter(q -> q.getPlayers().stream().anyMatch(p -> playerId.equals(p.getId())))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Jogador não encontrado em nenhum quiz: " + playerId));

        // 2) marca o jogador como inativo (thread-safe: sincroniza no quiz)
        Player player = quiz.getPlayers().stream()
                .filter(p -> playerId.equals(p.getId()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Jogador não encontrado no quiz: " + playerId));

        synchronized (quiz) {
            player.setActive(false);
        }

        // 3) envia evento para o admin com snapshot imutável do player
        PlayerPayload payload = new PlayerPayload(player.getId(), player.getName(), player.getScore(), player.getActive());
        adminSseRegistry.broadcast("player.exited", payload);

        // opcional: se quiser fechar a SSE do jogador aqui, faça no seu registry,
        // mas evite emitir "player.left" para não duplicar eventos.
        // Ex.: sseRegistry.completeAndForget(playerId); (se implementar esse método)

        return ResponseEntity.noContent().build();
    }
}
