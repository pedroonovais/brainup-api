package com.brainup.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.UUID;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Player {

    @Builder.Default
    private UUID id = UUID.randomUUID();

    // +String name
    private String name;

    // +int score
    private int score;

    // +Boolean active
    private Boolean active;

    // +Player(String name)
    public Player(String name) {
        this.name = name;
    }
}

