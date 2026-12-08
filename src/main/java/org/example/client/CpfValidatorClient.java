package org.example.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import org.example.CommunicatorGrpc;
import org.example.CpfRequest;
import org.example.CpfResponse;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CpfValidatorClient {
    private static final Logger logger = Logger.getLogger(CpfValidatorClient.class.getName());

    private final ManagedChannel channel;
    private final CommunicatorGrpc.CommunicatorBlockingStub blockingStub;

    public CpfValidatorClient(String host, int port) {
        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        blockingStub = CommunicatorGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    public boolean validateCpf(String cpf) {
        CpfRequest request = CpfRequest.newBuilder().setCpf(cpf).build();
        CpfResponse response;
        try {
            response = blockingStub.cpfCommunication(request);
            return response.getValid();
        } catch (StatusRuntimeException e) {
            logger.log(Level.WARNING, "RPC failed: {0}", e.getStatus());
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        CpfValidatorClient client = new CpfValidatorClient("localhost", 50051);
        boolean run = true;
        while (run) {
            System.out.println("CPF (apenas números): ");
            String cpf = scanner.next();
            String out = client.validateCpf(cpf) ? "VÁLIDO" : "INVÁLIDO";
            System.out.println("CPF: " + cpf + " => " + out);

            System.out.println("Continuar: (s/n)");
            run = scanner.next().equalsIgnoreCase("s");
        }
    }
}