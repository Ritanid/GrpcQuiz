package de.othr.vs;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class SampleClient {

    public static void main(String[] args) {

        String grpcServerDomain = "localhost";
        String target = grpcServerDomain + ":" + SampleServer.GRPC_SERVER_PORT;

        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();

        // Stub generieren

        // Message-Objekt erzeugen und Methodenaufruf über Stub
        
    }
}
