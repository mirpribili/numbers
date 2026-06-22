package numbers.server.adapter.in.grpc;

import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import numbers.generated.NumbersResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.PrimitiveIterator;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

class GrpcNumberStreamSession {

    private static final Logger log = LoggerFactory.getLogger(GrpcNumberStreamSession.class);

    private final PrimitiveIterator.OfLong iterator;
    private final StreamObserver<NumbersResponse> responseObserver;
    private final ServerCallStreamObserver<NumbersResponse> serverObserver;
    private final AtomicReference<ScheduledFuture<?>> futureRef = new AtomicReference<>();

    private Long pendingValue;
    private boolean completed;
    private boolean cancelled;

    GrpcNumberStreamSession(
            PrimitiveIterator.OfLong iterator,
            StreamObserver<NumbersResponse> responseObserver,
            ServerCallStreamObserver<NumbersResponse> serverObserver
    ) {
        this.iterator = iterator;
        this.responseObserver = responseObserver;
        this.serverObserver = serverObserver;
    }

    synchronized void setScheduledFuture(ScheduledFuture<?> future) {
        futureRef.set(future);
    }

    synchronized void onTick() {
        if (completed || cancelled) {
            return;
        }

        if (serverObserver.isCancelled()) {
            cancel();
            return;
        }

        try {
            if (pendingValue == null) {
                if (!iterator.hasNext()) {
                    complete();
                    return;
                }
                pendingValue = iterator.nextLong();
            }

            flushPendingIfTransportReady();
        } catch (Exception exception) {
            fail(exception);
        }
    }

    synchronized void onReady() {
        if (completed || cancelled) {
            return;
        }

        try {
            flushPendingIfTransportReady();
        } catch (Exception exception) {
            fail(exception);
        }
    }

    synchronized void cancel() {
        if (completed || cancelled) {
            return;
        }
        cancelled = true;
        cancelScheduledTask();
    }

    private void flushPendingIfTransportReady() {
        if (pendingValue == null || !serverObserver.isReady()) {
            return;
        }

        if (serverObserver.isCancelled()) {
            cancel();
            return;
        }

        long value = pendingValue;
        pendingValue = null;

        log.info("stream value:{}", value);
        responseObserver.onNext(
                NumbersResponse.newBuilder()
                        .setValue(value)
                        .build()
        );

        if (!iterator.hasNext()) {
            complete();
        }
    }

    private void complete() {
        if (completed || cancelled) {
            return;
        }

        completed = true;
        try {
            responseObserver.onCompleted();
        } finally {
            cancelScheduledTask();
        }
    }

    private void fail(Exception exception) {
        if (completed || cancelled) {
            return;
        }

        completed = true;
        try {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("error while streaming numbers")
                            .withCause(exception)
                            .asRuntimeException()
            );
        } finally {
            cancelScheduledTask();
        }
    }

    private void cancelScheduledTask() {
        var future = futureRef.get();
        if (future != null) {
            future.cancel(false);
        }
    }
}
