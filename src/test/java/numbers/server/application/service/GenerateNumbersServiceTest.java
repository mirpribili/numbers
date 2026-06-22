package numbers.server.application.service;

import numbers.common.domain.NumberRange;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.PrimitiveIterator;

import static org.assertj.core.api.Assertions.assertThat;

class GenerateNumbersServiceTest {

    private final GenerateNumbersService service = new GenerateNumbersService();

    @Test
    void shouldGenerateNumbersFromFirstValuePlusOneToLastValue() {
        var result = toList(service.generate(new NumberRange(0, 5)));

        assertThat(result).containsExactly(1L, 2L, 3L, 4L, 5L);
    }

    @Test
    void shouldGenerateOneNumberWhenRangeContainsOnlyNextValue() {
        var result = toList(service.generate(new NumberRange(9, 10)));

        assertThat(result).containsExactly(10L);
    }

    private List<Long> toList(PrimitiveIterator.OfLong iterator) {
        var result = new ArrayList<Long>();
        while (iterator.hasNext()) {
            result.add(iterator.nextLong());
        }
        return result;
    }
}
