package com.brainup.repository;

import com.brainup.model.Alternative;
import com.brainup.model.Player;
import com.brainup.model.Question;
import com.brainup.model.Quiz;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class QuizRepository {

    private final Map<UUID, Quiz> store = new ConcurrentHashMap<>();

    public QuizRepository() {
        seed();
    }

    /* ========== CRUD BÁSICO ========== */

    public List<Quiz> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Quiz> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public Quiz save(Quiz quiz) {
        if (quiz.getId() == null) {
            // garante um id
            try {
                var idField = Quiz.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(quiz, UUID.randomUUID());
            } catch (Exception ignored) {}
        }
        store.put(quiz.getId(), quiz);
        return quiz;
    }

    public void deleteById(UUID id) {
        store.remove(id);
    }

    public void clear() {
        store.clear();
    }

    /* ========== OPERACOES DE CONVENIENCIA ========== */

    public Player addPlayer(UUID quizId, Player player) {
        Quiz quiz = getRequired(quizId);
        quiz.addPlayer(player);
        return player;
    }

    public Question addQuestion(UUID quizId, Question question) {
        Quiz quiz = getRequired(quizId);
        quiz.getQuestions().add(question);
        return question;
    }

    public UUID anyQuizId() {
        return store.keySet().stream().findFirst().orElse(null);
    }

    private Quiz getRequired(UUID quizId) {
        Quiz quiz = store.get(quizId);
        if (quiz == null) throw new NoSuchElementException("Quiz not found: " + quizId);
        return quiz;
    }

    /* ========== DADOS DE EXEMPLO ========== */

    private void seed() {
        // Players
        Player alice = Player.builder().name("Alice").score(0).active(true).build();
        Player bob   = Player.builder().name("Bob").score(0).active(true).build();

        // Q1
        Alternative a1 = Alternative.builder().text("Paris").correct(true).build();
        Alternative a2 = Alternative.builder().text("London").correct(false).build();
        Alternative a3 = Alternative.builder().text("Rome").correct(false).build();
        Alternative a4 = Alternative.builder().text("Berlin").correct(false).build();

        Question q1 = Question.builder()
                .text("What is the capital of France?")
                .alternatives(new ArrayList<>(List.of(a1, a2, a3, a4)))
                .build();

        // Q2
        Alternative b1 = Alternative.builder().text("3").correct(false).build();
        Alternative b2 = Alternative.builder().text("4").correct(true).build();
        Alternative b3 = Alternative.builder().text("5").correct(false).build();
        Alternative b4 = Alternative.builder().text("2").correct(false).build();

        Question q2 = Question.builder()
                .text("2 + 2 = ?")
                .alternatives(new ArrayList<>(List.of(b1, b2, b3, b4)))
                .build();

        // Quiz
        Quiz quiz = Quiz.builder()
                .questions(new ArrayList<>(List.of(q1, q2)))
                .players(new ArrayList<>(List.of(alice, bob)))
                .build();

        store.put(quiz.getId(), quiz);
    }
}
