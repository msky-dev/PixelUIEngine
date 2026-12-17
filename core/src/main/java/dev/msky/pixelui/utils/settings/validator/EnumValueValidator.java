package dev.msky.pixelui.utils.settings.validator;


import dev.msky.pixelui.utils.settings.ValueValidator;

import java.util.HashSet;

public class EnumValueValidator<T extends Enum<T>> implements ValueValidator<T> {
    private final Class<T> enumClass;
    private final HashSet<T> allowedValuesSet;

    public EnumValueValidator(Class<T> enumClass) {
        this(enumClass, null);
    }

    public EnumValueValidator(Class<T> enumClass, T[] allowedValues) {
        this.enumClass = enumClass;
        this.allowedValuesSet = new HashSet<>();
        if (allowedValues != null) {
            for (int i = 0; i < allowedValues.length; i++) {
                if (allowedValues[i] != null) allowedValuesSet.add(allowedValues[i]);
            }
        }
    }

    @Override
    public boolean isValueValid(String value) {
        try {
            T enumValue = fromString(value);
            return allowedValuesSet.isEmpty() || allowedValuesSet.contains(enumValue);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public T fromString(String value) {
        if (value == null) throw new IllegalArgumentException("Enum value cannot be null");
        return Enum.valueOf(enumClass, value);
    }

    @Override
    public String asString(T value) {
        return value == null ? null : value.name();
    }
}
