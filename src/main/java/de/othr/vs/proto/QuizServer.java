package de.othr.vs.proto;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.util.Scanner;

public class QuizServer {

    public static void main(String[] args) throws Exception {

        QuizGrpcService service = new QuizGrpcService();

        Server server = ServerBuilder
                .forPort(50051)
                .addService(service)
                .build()
                .start();

        System.out.println("Quiz-gRPC-Server läuft auf Port 50051");
        System.out.println("Admin-Befehle: next, scores");

        Thread admin = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);

            while (scanner.hasNextLine()) {
                String command = scanner.nextLine().trim();

                switch (command) {
                    case "next" -> service.nextQuestion();
                    case "scores" -> service.printScores();
                    default -> System.out.println("Unbekannter Admin-Befehl");
                }
            }
        });

        admin.setDaemon(true);
        admin.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            service.shutdown();
        }));

        server.awaitTermination();
    }
}