package com.brainup.controller;

import com.brainup.sse.SseRegistry;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class PlayerStreamController {

    private final SseRegistry sseRegistry;

    public PlayerStreamController(SseRegistry sseRegistry) {
        this.sseRegistry = sseRegistry;
    }

    @GetMapping(value = "/stream/player", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connect(@RequestParam UUID playerId) {
        return sseRegistry.getOrCreate(playerId);
    }
}
