package com.brainup.controller;

import com.brainup.sse.AdminSseRegistry;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
// não coloque @RequestMapping na classe
@CrossOrigin(origins = "http://localhost:3000") // ajuste conforme seu front
public class AdminStreamController {

    private final AdminSseRegistry adminSseRegistry;

    public AdminStreamController(AdminSseRegistry adminSseRegistry) {
        this.adminSseRegistry = adminSseRegistry;
    }

    // ESTE é o endpoint que seu front acessa
    @GetMapping(value = "/stream/admin", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter openAdminStream(@RequestParam(value = "adminId", required = false) UUID adminId) {
        UUID id = (adminId != null) ? adminId : UUID.randomUUID();
        SseEmitter emitter = adminSseRegistry.createAndStore(id);
        try {
            emitter.send(SseEmitter.event().name("connected").data(id.toString()));
        } catch (Exception ignored) {}
        return emitter;
    }
}
