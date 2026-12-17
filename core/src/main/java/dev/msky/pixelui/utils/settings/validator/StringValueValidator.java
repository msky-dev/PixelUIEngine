package dev.msky.pixelui.utils.settings.validator;

import com.badlogic.gdx.utils.ObjectSet;
import dev.msky.pixelui.utils.settings.ValueValidator;

public class StringValueValidator implements ValueValidator<String> {

    private final ObjectSet<String> allowedValuesSet;

    private final int lengthMin, lengthMax;

    public StringValueValidator() {
        this(null, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public StringValueValidator(String[] allowedValues) {
        this(allowedValues, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public StringValueValidator(int lengthMin, int lengthMax) {
        this(null, lengthMin, lengthMax);
    }

    public StringValueValidator(String[] allowedValues, int lengthMin, int lengthMax) {
        this.lengthMin = lengthMin;
        this.lengthMax = lengthMax;
        this.allowedValuesSet = new ObjectSet<>();
        if (allowedValues != null) {
            for (int i = 0; i < allowedValues.length; i++) {
                if (allowedValues[i] != null) allowedValuesSet.add(allowedValues[i]);
            }
        }
    }

    @Override
    public boolean isValueValid(String value) {
        if (value == null) return false;
        if (!this.allowedValuesSet.isEmpty() && !this.allowedValuesSet.contains(value)) return false;
        return value.length() >= lengthMin && value.length() <= lengthMax;
    }

    @Override
    public String fromString(String value) {
        if (value == null) throw new IllegalArgumentException("String value cannot be null");
        return value;
    }

    @Override
    public String asString(String value) {
        return value;
    }
}
