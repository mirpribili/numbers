package numbers.common.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NumberRangeTest {

    @Test
    void shouldCreateValidRange() {
        var range = new NumberRange(0, 30);

        assertThat(range.firstValue()).isEqualTo(0);
        assertThat(range.lastValue()).isEqualTo(30);
    }

    @Test
    void shouldRejectRangeWhenFirstValueEqualsLastValue() {
        assertThatThrownBy(() -> new NumberRange(10, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstValue must be less than lastValue");
    }

    @Test
    void shouldRejectRangeWhenFirstValueGreaterThanLastValue() {
        assertThatThrownBy(() -> new NumberRange(30, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstValue must be less than lastValue");
    }
}
