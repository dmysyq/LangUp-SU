package com.example.langup.presentation.ui.grammar;

import java.util.ArrayList;
import java.util.List;

public class GrammarExercise {
    private final String sentence;
    private final List<String> options;
    private final String correctAnswer;
    private String selectedAnswer;

    public GrammarExercise(String sentence, List<String> options, String correctAnswer) {
        this.sentence = sentence;
        // Some scene files contain empty options; they render as blank choices.
        List<String> cleaned = new ArrayList<>();
        if (options != null) {
            for (String o : options) {
                if (o != null && !o.trim().isEmpty()) cleaned.add(o);
            }
        }
        this.options = cleaned;
        this.correctAnswer = correctAnswer;
        this.selectedAnswer = null;
    }

    public String getSentence() {
        return sentence;
    }

    public List<String> getOptions() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public String getSelectedAnswer() {
        return selectedAnswer;
    }

    public void setSelectedAnswer(String selectedAnswer) {
        this.selectedAnswer = selectedAnswer;
    }

    public boolean isAnswered() {
        return selectedAnswer != null;
    }

    public boolean isCorrect() {
        return selectedAnswer != null && selectedAnswer.equals(correctAnswer);
    }
} 