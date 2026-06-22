package numbers.client.adapter.in.console;

import numbers.client.application.service.CurrentValueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConsoleClientRunner {

    private static final Logger log = LoggerFactory.getLogger(ConsoleClientRunner.class);

    private final CurrentValueService currentValueService;
    private final int iterations;
    private final long delayMillis;

    public ConsoleClientRunner(
            CurrentValueService currentValueService,
            int iterations,
            long delayMillis
    ) {
        this.currentValueService = currentValueService;
        this.iterations = iterations;
        this.delayMillis = delayMillis;
    }

    public void run() throws InterruptedException {
        for (int i = 0; i < iterations; i++) {
            long currentValue = currentValueService.calculateNextValue();
            log.info("currentValue:{}", currentValue);

            Thread.sleep(delayMillis);
        }
    }
}
