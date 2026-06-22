package numbers.server.application.port.in;

import numbers.common.domain.NumberRange;

import java.util.PrimitiveIterator;

public interface GenerateNumbersUseCase {

    PrimitiveIterator.OfLong generate(NumberRange range);
}
