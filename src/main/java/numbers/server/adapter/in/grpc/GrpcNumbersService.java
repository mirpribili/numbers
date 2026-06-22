package numbers.server.adapter.in.grpc;

import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import numbers.common.domain.NumberRange;
import numbers.generated.NumbersRequest;
import numbers.generated.NumbersResponse;
import numbers.generated.NumbersServiceGrpc;
import numbers.server.application.port.in.GenerateNumbersUseCase;

import java.time.Duration;
import java.util.PrimitiveIterator;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GrpcNumbersService extends NumbersServiceGrpc.NumbersServiceImplBase {

    private final GenerateNumbersUseCase generateNumbersUseCase;
    private final ScheduledExecutorService scheduler;
    private final Duration generationInterval;

    public GrpcNumbersService(
            GenerateNumbersUseCase generateNumbersUseCase,
            ScheduledExecutorService scheduler,
            Duration generationInterval
    ) {
        if (generationInterval == null || generationInterval.toMillis() <= 0) {
            throw new IllegalArgumentException("generationInterval must be positive");
        }

        this.generateNumbersUseCase = generateNumbersUseCase;
        this.scheduler = scheduler;
        this.generationInterval = generationInterval;
    }

    @Override
    public void generateNumbers(
            NumbersRequest request,
            StreamObserver<NumbersResponse> responseObserver
    ) {
        final PrimitiveIterator.OfLong iterator;

        try {
            var range = new NumberRange(request.getFirstValue(), request.getLastValue());
            iterator = generateNumbersUseCase.generate(range);
        } catch (IllegalArgumentException exception) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(exception.getMessage())
                            .asRuntimeException()
            );
            return;
        }

        var serverObserver = (ServerCallStreamObserver<NumbersResponse>) responseObserver;
        var session = new GrpcNumberStreamSession(iterator, responseObserver, serverObserver);

        serverObserver.setOnCancelHandler(session::cancel);
        serverObserver.setOnReadyHandler(session::onReady);

        var future = scheduler.scheduleAtFixedRate(
                session::onTick,
                generationInterval.toMillis(),
                generationInterval.toMillis(),
                TimeUnit.MILLISECONDS
        );

        session.setScheduledFuture(future);
    }
}
