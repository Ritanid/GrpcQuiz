package de.othr.vs;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.protobuf.services.ProtoReflectionService;

import java.io.IOException;

public class SampleServer {

    public static final String SAMPLE_GRPC_HOST = "localhost";
    public static final int    SAMPLE_GRPC_PORT = 1234;

    public static void main(String[] args) throws IOException, InterruptedException {

        /*
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        
        Server server = Grpc.newServerBuilderForPort(GRPC_SERVER_PORT, InsecureServerCredentials.create())
                .executor(executor)
                .addService(new TestServiceImpl()) // TODO: Durch eigene Implementierung des Service ersetzen
                .build()
                .start();

        server.start();

        System.out.println("Server running...");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            executor.shutdownNow();
        }));

        server.awaitTermination(); // blocking call, prevent main from ending
        */
    }
}
