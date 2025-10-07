package com.brainup.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Alternative {

    @Builder.Default
    private UUID id = UUID.randomUUID();

    // +String text
    private String text;

    // +boolean correct
    private boolean correct;
}

