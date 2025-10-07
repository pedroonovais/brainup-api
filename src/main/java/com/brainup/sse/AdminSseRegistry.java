package com.brainup.sse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AdminSseRegistry {

    private final Map<UUID, SseEmitter> admins = new ConcurrentHashMap<>();

    /** Cria e armazena um emitter para um adminId específico (novo ou existente). */
    public SseEmitter createAndStore(UUID adminId) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L); // 30min
        admins.put(adminId, emitter);

        // Limpeza automática
        emitter.onCompletion(() -> admins.remove(adminId));
        emitter.onTimeout(() -> admins.remove(adminId));
        emitter.onError(e -> admins.remove(adminId));

        return emitter;
    }

    public SseEmitter get(UUID adminId) {
        return admins.get(adminId);
    }

    public void remove(UUID adminId) {
        admins.remove(adminId);
    }

    /** Envia um keep-alive para todos os admins (opcional). */
    public void pingAll() {
        admins.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("ping").data("ok"));
            } catch (IOException ignored) {
                admins.remove(id);
            }
        });
    }

    /** Broadcast para todos os administradores. */
    public void broadcast(String eventName, Object data) {
        admins.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException ignored) {
                admins.remove(id);
            }
        });
    }
}
