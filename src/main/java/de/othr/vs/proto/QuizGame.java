package de.othr.vs.proto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuizGame {

    private record Question(String text, String answer) {}

    private final List<Question> questions = List.of(
            new Question("Was ist die Hauptstadt von Italien?", "Rom"),
            new Question("Was ist 8 mal 7?", "56"),
            new Question("Wie viele Bits hat ein Byte?", "8"),
            new Question("Wofür steht CPU?", "Central Processing Unit"),
            new Question("Was ist die Hauptstadt von Frankreich?", "Paris")
    );

    private final Map<String, Integer> scores = new LinkedHashMap<>();

    private int questionIndex = -1;
    private String buzzerWinner;
    private boolean roundOpen;

    public void addPlayer(String player) {
        scores.putIfAbsent(player, 0);
    }

    public boolean hasNextQuestion() {
        return questionIndex + 1 < questions.size();
    }

    public String nextQuestion() {
        questionIndex++;
        buzzerWinner = null;
        roundOpen = true;
        return questions.get(questionIndex).text();
    }

    public boolean buzz(String player) {
        if (!roundOpen || buzzerWinner != null) {
            return false;
        }
        buzzerWinner = player;
        return true;
    }

    public boolean canAnswer(String player) {
        return roundOpen && player.equals(buzzerWinner);
    }

    public boolean answer(String player, String answer) {
        if (!canAnswer(player)) {
            return false;
        }

        boolean correct = questions.get(questionIndex)
                .answer().equalsIgnoreCase(answer.trim());

        if (correct) {
            scores.merge(player, 1, Integer::sum);
        }

        closeRound();
        return correct;
    }

    public void closeRound() {
        roundOpen = false;
        buzzerWinner = null;
    }

    public boolean isRoundOpen() {
        return roundOpen;
    }

    public String getBuzzerWinner() {
        return buzzerWinner;
    }

    public int getQuestionIndex() {
        return questionIndex;
    }

    public String getCorrectAnswer() {
        return questions.get(questionIndex).answer();
    }

    public String getScores() {
        return "Punktestand: " + scores;
    }
}