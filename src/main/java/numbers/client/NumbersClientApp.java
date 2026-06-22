package numbers.client;

import numbers.client.adapter.in.console.ConsoleClientRunner;
import numbers.client.adapter.out.grpc.ClientStreamObserver;
import numbers.client.adapter.out.grpc.GrpcNumbersClient;
import numbers.client.adapter.out.state.AtomicLatestServerValueStorage;
import numbers.client.application.service.CurrentValueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NumbersClientApp {

    private static final Logger log = LoggerFactory.getLogger(NumbersClientApp.class);

    private static final String HOST = "localhost";
    private static final int PORT = 8190;

    private static final long FIRST_VALUE = 0;
    private static final long LAST_VALUE = 30;

    private static final int CLIENT_ITERATIONS = 50;
    private static final long CLIENT_DELAY_MILLIS = 1_000;

    public static void main(String[] args) throws InterruptedException {
        log.info("numbers client is starting...");

        var latestServerValueStorage = new AtomicLatestServerValueStorage();
        var currentValueService = new CurrentValueService(latestServerValueStorage);
        var clientStreamObserver = new ClientStreamObserver(latestServerValueStorage);
        var consoleClientRunner = new ConsoleClientRunner(
                currentValueService,
                CLIENT_ITERATIONS,
                CLIENT_DELAY_MILLIS
        );

        try (var grpcNumbersClient = new GrpcNumbersClient(HOST, PORT)) {
            grpcNumbersClient.startNumbersStream(FIRST_VALUE, LAST_VALUE, clientStreamObserver);
            consoleClientRunner.run();
        }
    }
}
