package dev.msky.pixelui.utils.settings.validator;


import dev.msky.pixelui.utils.settings.ValueValidator;

public class DecimalValueValidator implements ValueValidator<Float> {

    public final float rangeFrom, rangeTo;

    public DecimalValueValidator() {
        this(-Float.MAX_VALUE, Float.MAX_VALUE);
    }

    public DecimalValueValidator(float rangeFrom, float rangeTo) {
        this.rangeFrom = rangeFrom;
        this.rangeTo = Math.max(rangeTo, rangeFrom);
    }

    @Override
    public boolean isValueValid(String value) {
        try {
            float v = fromString(value);
            return v >= rangeFrom && v <= rangeTo;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public Float fromString(String value) {
        if (value == null) throw new IllegalArgumentException("Decimal value cannot be null");
        return Float.valueOf(value);
    }

    @Override
    public String asString(Float value) {
        return value == null ? null : value.toString();
    }
}