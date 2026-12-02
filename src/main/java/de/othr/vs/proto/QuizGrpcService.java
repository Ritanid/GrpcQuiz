package de.othr.vs.proto;

import io.grpc.stub.StreamObserver;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

public class QuizGrpcService extends QuizServiceGrpc.QuizServiceImplBase {

    private final QuizGame game = new QuizGame();
    private final ReentrantLock lock = new ReentrantLock();

    private final Map<String, StreamObserver<ServerMessage>> clients =
            new LinkedHashMap<>();

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private ScheduledFuture<?> timeoutFuture;

    @Override
    public StreamObserver<ClientMessage> play(StreamObserver<ServerMessage> responseObserver) {

        return new StreamObserver<>() {

            private String player;
            private boolean closed;

            @Override
            public void onNext(ClientMessage request) {
                lock.lock();
                try {
                    if (closed) return;

                    if (player == null && request.getCommand() != ClientCommand.JOIN && request.getCommand() != ClientCommand.QUIT) {
                        send(responseObserver, "Bitte zuerst anmelden");
                        return;
                    }

                    switch (request.getCommand()) {

                        case JOIN -> {
                            String name = request.getPlayer().trim();

                            if (player != null || name.isBlank() || clients.containsKey(name)) {
                                send(responseObserver, "Ungültiger oder bereits vergebener Name");
                                return;
                            }

                            player = name;
                            clients.put(player, responseObserver);
                            game.addPlayer(player);
                            broadcast(player + " ist beigetreten");
                        }

                        case BUZZ -> {
                            if (game.buzz(player)) {
                                broadcast(player + " hat zuerst gebuzzert!");
                            } else {
                                send(responseObserver, "Buzzern nicht möglich");
                            }
                        }

                        case ANSWER -> {
                            if (!game.canAnswer(player)) {
                                send(responseObserver, "Du darfst momentan nicht antworten");
                                return;
                            }

                            boolean correct = game.answer(player, request.getPayload());
                            cancelTimeout();

                            if (correct) {
                                broadcast(player + " hat richtig geantwortet!");
                            } else {
                                broadcast(player + " hat falsch geantwortet!");
                                broadcast("Richtige Antwort: " + game.getCorrectAnswer());
                            }

                            broadcast(game.getScores());
                        }

                        case SCORES -> send(responseObserver, game.getScores());

                        case QUIT -> finish(true);

                        default -> send(responseObserver, "Unbekannter Befehl");
                    }
                } finally {
                    lock.unlock();
                }
            }

            @Override
            public void onError(Throwable t) {
                lock.lock();
                try {
                    finish(false);
                } finally {
                    lock.unlock();
                }
            }

            @Override
            public void onCompleted() {
                lock.lock();
                try {
                    finish(true);
                } finally {
                    lock.unlock();
                }
            }

            private void finish(boolean completeStream) {
                if (closed) return;
                closed = true;

                if (player != null) {
                    clients.remove(player);
                    broadcast(player + " hat das Quiz verlassen");

                    if (player.equals(game.getBuzzerWinner())) {
                        game.closeRound();
                        cancelTimeout();
                        broadcast("Runde beendet: Buzzer-Gewinner hat das Quiz verlassen");
                    }
                }

                if (completeStream) {
                    responseObserver.onCompleted();
                }
            }
        };
    }

    public void nextQuestion() {
        lock.lock();
        try {
            if (clients.isEmpty()) {
                System.out.println("Keine Spieler angemeldet");
                return;
            }

            if (game.isRoundOpen()) {
                System.out.println("Die aktuelle Runde läuft noch");
                return;
            }

            if (!game.hasNextQuestion()) {
                broadcast("Quiz beendet! " + game.getScores());
                return;
            }

            cancelTimeout();

            String question = game.nextQuestion();
            int round = game.getQuestionIndex();

            broadcast("FRAGE: " + question);
            broadcast("Ihr habt 30 Sekunden Zeit!");

            timeoutFuture = scheduler.schedule(
                    () -> timeout(round), 30, TimeUnit.SECONDS);

        } finally {
            lock.unlock();
        }
    }

    private void timeout(int round) {
        lock.lock();
        try {
            if (game.isRoundOpen() && game.getQuestionIndex() == round) {
                game.closeRound();
                broadcast("Zeit abgelaufen!");
                broadcast("Richtige Antwort: " + game.getCorrectAnswer());
            }
        } finally {
            lock.unlock();
        }
    }

    private void cancelTimeout() {
        if (timeoutFuture != null) {
            timeoutFuture.cancel(false);
            timeoutFuture = null;
        }
    }

    private void send(StreamObserver<ServerMessage> client, String text) {
        try {
            client.onNext(ServerMessage.newBuilder().setText(text).build());
        } catch (RuntimeException e) {
            System.out.println("Senden fehlgeschlagen: " + e.getMessage());
        }
    }

    private void broadcast(String text) {
        System.out.println(text);
        for (var client : clients.values()) {
            send(client, text);
        }
    }

    public void printScores() {
        lock.lock();
        try {
            System.out.println(game.getScores());
        } finally {
            lock.unlock();
        }
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }
}