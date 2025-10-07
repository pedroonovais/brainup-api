package com.brainup.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class GameStateService {
    private final AtomicInteger currentQuestion = new AtomicInteger(0);

    public int setCurrentQuestion(int q) { currentQuestion.set(q); return q; }
    public int getCurrentQuestion() { return currentQuestion.get(); }
}
