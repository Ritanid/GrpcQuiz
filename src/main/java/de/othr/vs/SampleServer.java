package de.othr.vs;

import de.othr.vs.grpc.Aaa;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.protobuf.services.ProtoReflectionService;

import java.io.IOException;

public class SampleServer {

    public static final String SAMPLE_GRPC_HOST = "localhost";
    public static final int    SAMPLE_GRPC_PORT = 1234;

    public static void main(String[] args) throws IOException, InterruptedException {

        /*
        Server server = ServerBuilder.forPort(SAMPLE_GRPC_PORT)
                .addService(ProtoReflectionService.newInstance()) // For easier testing with clients like grpcui or grpcurl; remove for production
                .addService(new MyServiceImpl())
                .build();

        server.start();

        System.out.println("Server running...");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.shutdownNow()));

        server.awaitTermination();
        */
    }
}
