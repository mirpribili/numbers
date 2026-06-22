package numbers.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import numbers.server.adapter.in.grpc.GrpcNumbersService;
import numbers.server.application.service.GenerateNumbersService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class NumbersServerApp {

    private static final Logger log = LoggerFactory.getLogger(NumbersServerApp.class);

    private static final int PORT = 8190;

    public static void main(String[] args) throws IOException, InterruptedException {
        var scheduler = createScheduler();
        var generateNumbersUseCase = new GenerateNumbersService();
        var grpcNumbersService = new GrpcNumbersService(
                generateNumbersUseCase,
                scheduler,
                Duration.ofSeconds(2)
        );

        var server = ServerBuilder.forPort(PORT)
                .addService(grpcNumbersService)
                .build();

        startServer(server, scheduler);
    }

    private static ScheduledThreadPoolExecutor createScheduler() {
        var scheduler = new ScheduledThreadPoolExecutor(4);
        scheduler.setRemoveOnCancelPolicy(true);
        return scheduler;
    }

    private static void startServer(Server server, ScheduledExecutorService scheduler)
            throws IOException, InterruptedException {
        server.start();
        log.info("numbers server started on port {}", server.getPort());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("numbers server is stopping...");
            server.shutdown();
            scheduler.shutdown();

            try {
                if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                server.shutdownNow();
            }
        }));

        server.awaitTermination();
    }
}
