package numbers.client.application.service;

import numbers.client.application.port.out.LatestServerValueStorage;

public class CurrentValueService {

    private final LatestServerValueStorage latestServerValueStorage;

    private long currentValue;

    public CurrentValueService(LatestServerValueStorage latestServerValueStorage) {
        this.latestServerValueStorage = latestServerValueStorage;
    }

    public long calculateNextValue() {
        var serverValue = latestServerValueStorage.consumeLatest();

        currentValue = serverValue.isPresent()
                ? currentValue + serverValue.getAsLong() + 1
                : currentValue + 1;

        return currentValue;
    }
}
