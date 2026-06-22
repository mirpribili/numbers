package numbers.client.application.service;

import numbers.client.adapter.out.state.AtomicLatestServerValueStorage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CurrentValueServiceTest {

    @Test
    void shouldIncreaseCurrentValueByOneWhenServerValueWasNotReceived() {
        var storage = new AtomicLatestServerValueStorage();
        var service = new CurrentValueService(storage);

        assertThat(service.calculateNextValue()).isEqualTo(1);
        assertThat(service.calculateNextValue()).isEqualTo(2);
    }

    @Test
    void shouldUseServerValueOnlyOnce() {
        var storage = new AtomicLatestServerValueStorage();
        var service = new CurrentValueService(storage);

        assertThat(service.calculateNextValue()).isEqualTo(1);

        storage.update(2);

        assertThat(service.calculateNextValue()).isEqualTo(4);
        assertThat(service.calculateNextValue()).isEqualTo(5);

        storage.update(3);

        assertThat(service.calculateNextValue()).isEqualTo(9);
        assertThat(service.calculateNextValue()).isEqualTo(10);
    }

    @Test
    void shouldUseOnlyLatestServerValueWhenSeveralValuesWereReceived() {
        var storage = new AtomicLatestServerValueStorage();
        var service = new CurrentValueService(storage);

        assertThat(service.calculateNextValue()).isEqualTo(1);

        storage.update(2);
        storage.update(3);
        storage.update(4);

        assertThat(service.calculateNextValue()).isEqualTo(6);
        assertThat(service.calculateNextValue()).isEqualTo(7);
    }
}
