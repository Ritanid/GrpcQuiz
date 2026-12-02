package de.othr.vs.proto;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class QuizClient {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 50051)
                .usePlaintext()
                .build();

        var stub = QuizServiceGrpc.newStub(channel);
        CountDownLatch finished = new CountDownLatch(1);

        StreamObserver<ServerMessage> serverAntworten = new StreamObserver<>() {

            @Override
            public void onNext(ServerMessage message) {
                System.out.println("SERVER > " + message.getText());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Verbindungsfehler: " + t.getMessage());
                finished.countDown();
            }

            @Override
            public void onCompleted() {
                System.out.println("Verbindung beendet");
                finished.countDown();
            }
        };

        StreamObserver<ClientMessage> zumServer = stub.play(serverAntworten);

        try {
            System.out.print("Spielername: ");
            String name = scanner.nextLine();

            zumServer.onNext(ClientMessage.newBuilder()
                    .setCommand(ClientCommand.JOIN)
                    .setPlayer(name)
                    .build());

            System.out.println("Befehle: buzz, answer <Antwort>, scores, quit");

            while (finished.getCount() > 0 && scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();

                if (finished.getCount() == 0) break;

                if (input.equalsIgnoreCase("buzz")) {
                    send(zumServer, ClientCommand.BUZZ, "");

                } else if (input.regionMatches(true, 0, "answer ", 0, 7)) {
                    send(zumServer, ClientCommand.ANSWER, input.substring(7));

                } else if (input.equalsIgnoreCase("scores")) {
                    send(zumServer, ClientCommand.SCORES, "");

                } else if (input.equalsIgnoreCase("quit")) {
                    send(zumServer, ClientCommand.QUIT, "");
                    break;

                } else {
                    System.out.println("Unbekannter Befehl");
                }
            }
        } finally {
            if (finished.getCount() > 0) {
                zumServer.onCompleted();
            }

            finished.await(5, TimeUnit.SECONDS);
            channel.shutdownNow();
        }
    }

    private static void send(StreamObserver<ClientMessage> server,
                             ClientCommand command, String payload) {

        server.onNext(ClientMessage.newBuilder()
                .setCommand(command)
                .setPayload(payload)
                .build());
    }
}