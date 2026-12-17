package dev.msky.pixelui.utils.settings.validator;


import dev.msky.pixelui.utils.settings.ValueValidator;

public class BooleanValueValidator implements ValueValidator<Boolean> {
    @Override
    public boolean isValueValid(String value) {
        return value != null && ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value));
    }

    @Override
    public Boolean fromString(String value) {
        if (!isValueValid(value)) throw new IllegalArgumentException("Invalid boolean value: " + value);
        return Boolean.valueOf(value);
    }

    @Override
    public String asString(Boolean value) {
        return value == null ? null : value.toString();
    }
}