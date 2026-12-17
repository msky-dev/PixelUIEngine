package dev.msky.pixelui.utils.settings.validator;


import dev.msky.pixelui.utils.settings.ValueValidator;

public class NumberValueValidator implements ValueValidator<Integer> {

    public final int rangeFrom, rangeTo;

    public NumberValueValidator() {
        this(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public NumberValueValidator(int rangeFrom, int rangeTo) {
        this.rangeFrom = rangeFrom;
        this.rangeTo = Math.max(rangeTo, rangeFrom);
    }

    @Override
    public boolean isValueValid(String value) {
        try {
            int v = fromString(value);
            return v >= rangeFrom && v <= rangeTo;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public Integer fromString(String value) {
        if (value == null) throw new IllegalArgumentException("Number value cannot be null");
        return Integer.valueOf(value);
    }

    @Override
    public String asString(Integer value) {
        return value == null ? null : value.toString();
    }
}
