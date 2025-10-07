package com.brainup.sse;

import com.brainup.dto.PlayerPayload;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseRegistry {

    private final Map<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerPayload> players = new ConcurrentHashMap<>();
    private final AdminSseRegistry adminSseRegistry;

    public SseRegistry(AdminSseRegistry adminSseRegistry) {
        this.adminSseRegistry = adminSseRegistry;
    }

    public SseEmitter createAndStore(UUID playerId, PlayerPayload payload) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        emitters.put(playerId, emitter);
        players.put(playerId, payload);

        Runnable cleanup = () -> {
            emitters.remove(playerId);
            PlayerPayload pp = players.remove(playerId);
            if (pp != null) {
                try { adminSseRegistry.broadcast("player.exited", pp); } catch (Exception ignored) {}
            }
        };
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        return emitter;
    }

    public SseEmitter get(UUID playerId) { return emitters.get(playerId); }

    public void remove(UUID playerId) {
        SseEmitter e = emitters.remove(playerId);
        PlayerPayload pp = players.remove(playerId);
        if (e != null) e.complete();
        if (pp != null) {
            try { adminSseRegistry.broadcast("player.exited", pp); } catch (Exception ignored) {}
        }
    }

    /** (opcional) broadcast para todos os jogadores — útil se quiser enviar a pergunta a todos */
    public void broadcastToAllPlayers(String eventName, Object data) {
        emitters.forEach((id, emitter) -> {
            try { emitter.send(SseEmitter.event().name(eventName).data(data)); }
            catch (IOException ex) { remove(id); }
        });
    }

    // dentro da classe SseRegistry
    public SseEmitter getOrCreate(UUID playerId) {
        SseEmitter emitter = emitters.get(playerId);
        if (emitter != null) return emitter;

        // 0L = sem timeout; use um valor se preferir (ex.: Duration.ofMinutes(30).toMillis())
        SseEmitter e = new SseEmitter(0L);
        emitters.put(playerId, e);

        e.onCompletion(() -> remove(playerId));
        e.onTimeout(() -> remove(playerId));
        try { e.send(SseEmitter.event().name("connected").data(playerId.toString())); } catch (IOException ignored) {}
        return e;
    }

    public void setPayload(UUID playerId, PlayerPayload payload) {
        players.put(playerId, payload);
    }
}
