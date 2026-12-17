package dev.msky.pixelui.utils.settings.validator;

import com.badlogic.gdx.utils.ObjectSet;
import dev.msky.pixelui.utils.settings.SettingsManager;
import dev.msky.pixelui.utils.settings.ValueValidator;

import java.util.ArrayList;

public class StringListValueValidator implements ValueValidator<String[]> {
    private final ObjectSet<String> allowedValuesSet;

    public final int listSizeMin, listSizeMax;

    public final int listEntryLengthMin, listEntryLengthMax;


    public StringListValueValidator() {
        this(null, 0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
    }

    public StringListValueValidator(String[] allowedValues) {
        this(allowedValues, 0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
    }

    public StringListValueValidator(String[] allowedValues, int listSizeMin, int listSizeMax) {
        this(allowedValues, listSizeMin, listSizeMax, 0, Integer.MAX_VALUE);
    }

    public StringListValueValidator(int listSizeMin, int listSizeMax) {
        this(null, listSizeMin, listSizeMax, 0, Integer.MAX_VALUE);
    }

    public StringListValueValidator(int listSizeMin, int listSizeMax, int listEntryLengthMin, int listEntryLengthMax) {
        this(null, listSizeMin, listSizeMax, listEntryLengthMin, listEntryLengthMax);
    }

    public StringListValueValidator(String[] allowedValues, int listSizeMin, int listSizeMax, int listEntryLengthMin, int listEntryLengthMax) {
        this.listSizeMin = listSizeMin;
        this.listSizeMax = listSizeMax;
        this.listEntryLengthMin = listEntryLengthMin;
        this.listEntryLengthMax = listEntryLengthMax;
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
        String[] stringList = fromString(value);
        if (stringList.length < listSizeMin || stringList.length > listSizeMax) return false;
        for (int i = 0; i < stringList.length; i++) {
            final String listEntry = stringList[i];
            if (!this.allowedValuesSet.isEmpty() && !this.allowedValuesSet.contains(listEntry)) return false;
            if (listEntry.length() < listEntryLengthMin || listEntry.length() > listEntryLengthMax) return false;
        }
        return true;
    }

    @Override
    public String[] fromString(String value) {
        if (value == null) throw new IllegalArgumentException("String list value cannot be null");
        ArrayList<String> result = new ArrayList<>();
        StringBuilder item = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (escaped) {
                if (character == '\\' || character == SettingsManager.STRING_LIST_DELIMITER.charAt(0)) {
                    item.append(character);
                } else {
                    item.append('\\').append(character);
                }
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else if (character == SettingsManager.STRING_LIST_DELIMITER.charAt(0)) {
                result.add(item.toString());
                item.setLength(0);
            } else {
                item.append(character);
            }
        }
        if (escaped) item.append('\\');
        result.add(item.toString());
        return result.toArray(String[]::new);
    }

    @Override
    public String asString(String[] value) {
        if (value == null) return null;
        StringBuilder encoded = new StringBuilder();
        for (int i = 0; i < value.length; i++) {
            if (i > 0) encoded.append(SettingsManager.STRING_LIST_DELIMITER);
            String entry = String.valueOf(value[i]);
            for (int j = 0; j < entry.length(); j++) {
                char character = entry.charAt(j);
                if (character == '\\' || character == SettingsManager.STRING_LIST_DELIMITER.charAt(0)) encoded.append('\\');
                encoded.append(character);
            }
        }
        return encoded.toString();
    }
}
