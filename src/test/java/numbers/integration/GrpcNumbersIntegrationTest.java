package numbers.integration;

import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import numbers.generated.NumbersRequest;
import numbers.generated.NumbersResponse;
import numbers.generated.NumbersServiceGrpc;
import numbers.server.adapter.in.grpc.GrpcNumbersService;
import numbers.server.application.service.GenerateNumbersService;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class GrpcNumbersIntegrationTest {

    @Test
    void shouldStreamGeneratedNumbersFromServerToClient() throws Exception {
        var scheduler = Executors.newSingleThreadScheduledExecutor();
        Server server = ServerBuilder.forPort(0)
                .addService(new GrpcNumbersService(
                        new GenerateNumbersService(),
                        scheduler,
                        Duration.ofMillis(20)
                ))
                .build()
                .start();

        var channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                .usePlaintext()
                .build();

        try {
            var values = new CopyOnWriteArrayList<Long>();
            var error = new AtomicReference<Throwable>();
            var completed = new CountDownLatch(1);

            var request = NumbersRequest.newBuilder()
                    .setFirstValue(0)
                    .setLastValue(3)
                    .build();

            NumbersServiceGrpc.newStub(channel).generateNumbers(request, new StreamObserver<>() {
                @Override
                public void onNext(NumbersResponse response) {
                    values.add(response.getValue());
                }

                @Override
                public void onError(Throwable throwable) {
                    error.set(throwable);
                    completed.countDown();
                }

                @Override
                public void onCompleted() {
                    completed.countDown();
                }
            });

            assertThat(completed.await(1, TimeUnit.SECONDS)).isTrue();
            assertThat(error.get()).isNull();
            assertThat((List<Long>) values).containsExactly(1L, 2L, 3L);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
            scheduler.shutdownNow();
        }
    }
}
