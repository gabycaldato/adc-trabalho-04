package org.example.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import org.example.CommunicatorGrpc;
import org.example.CpfRequest;
import org.example.CpfResponse;

import java.io.IOException;
import java.util.logging.Logger;


public class CpfValidatorServer {
    private static final Logger logger = Logger.getLogger(CpfValidatorServer.class.getName());

    private Server server;

    private void start() throws IOException {
        int port = 50051;
        server = ServerBuilder.forPort(port)
                .addService(new CommunicatorImpl())
                .build()
                .start();
        logger.info("Server started, listening on " + port);
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                // Use stderr here since the logger may have been reset by its JVM shutdown hook.
                System.err.println("*** shutting down gRPC server since JVM is shutting down");
                CpfValidatorServer.this.stop();
                System.err.println("*** server shut down");
            }
        });
    }

    private void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    private void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    static void main() throws IOException, InterruptedException {
        final CpfValidatorServer server = new CpfValidatorServer();
        server.start();
        server.blockUntilShutdown();
    }

    private static class CommunicatorImpl extends CommunicatorGrpc.CommunicatorImplBase {
        CpfValidator cpfValidator  = new CpfValidator();

        @Override
        public void cpfCommunication(CpfRequest req, StreamObserver<CpfResponse> responseObserver) {
            String cpf = req.getCpf();
            boolean isValid = cpfValidator.valid(cpf);

            CpfResponse reply = CpfResponse.newBuilder().setCpf(cpf).setValid(isValid).build();

            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        }
    }
}