package com.brainup.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Quiz {

    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @Builder.Default
    private List<Player> players = new ArrayList<>();

    // +addPlayer(Player player): void
    public void addPlayer(Player player) {
        this.players.add(player);
    }
}
