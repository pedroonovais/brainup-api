package com.brainup.dto;

import com.brainup.model.Player;
import java.util.UUID;

public record PlayerPayload(UUID id, String name, int score, Boolean active) {
    public static PlayerPayload from(Player p) {
        return new PlayerPayload(p.getId(), p.getName(), p.getScore(), p.getActive());
    }
}
