package de.othr.vs;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SampleServer {

    public static final int GRPC_SERVER_PORT = 1234;

    static void main() throws IOException, InterruptedException {

        /*
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        
        Server server = Grpc.newServerBuilderForPort(GRPC_SERVER_PORT, InsecureServerCredentials.create())
                .executor(executor)
                .addService(new TestServiceImpl()) // TODO: Durch eigene Implementierung des Service ersetzen
                .build()
                .start();

        System.out.println("Server running...");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            executor.shutdownNow();
        }));

        server.awaitTermination(); // blocking call, prevent main from ending
        */
    }
}
