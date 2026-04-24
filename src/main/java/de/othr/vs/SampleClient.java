package de.othr.vs;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.TimeUnit;

public class SampleClient {

    public static void main(String[] args) throws InterruptedException {

        String grpcServerDomain = "localhost";
        String target = grpcServerDomain + ":" + SampleServer.GRPC_SERVER_PORT;

        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();

        // Stub generieren

        // Message-Objekt erzeugen und Methodenaufruf über Stub


        // Client noch für Antwort (Callback) vom Server am Leben erhalten
        channel.awaitTermination(1l, TimeUnit.SECONDS);
    }
}
