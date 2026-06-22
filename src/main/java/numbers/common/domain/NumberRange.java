package numbers.common.domain;

public record NumberRange(long firstValue, long lastValue) {

    public NumberRange {
        if (firstValue >= lastValue) {
            throw new IllegalArgumentException("firstValue must be less than lastValue");
        }
    }
}
