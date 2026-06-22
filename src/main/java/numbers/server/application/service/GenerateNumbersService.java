package numbers.server.application.service;

import numbers.common.domain.NumberRange;
import numbers.server.application.port.in.GenerateNumbersUseCase;

import java.util.PrimitiveIterator;
import java.util.stream.LongStream;

public class GenerateNumbersService implements GenerateNumbersUseCase {

    @Override
    public PrimitiveIterator.OfLong generate(NumberRange range) {
        return LongStream.rangeClosed(range.firstValue() + 1, range.lastValue())
                .iterator();
    }
}
