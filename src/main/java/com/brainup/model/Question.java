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
public class Question {

    @Builder.Default
    private UUID id = UUID.randomUUID();

    // +String text
    private String text;

    // +List alternatives
    @Builder.Default
    private List<Alternative> alternatives = new ArrayList<>();
}

