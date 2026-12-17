package dev.msky.pixelui.utils.settings;

public interface ValueValidator<T> {

    boolean isValueValid(String value);

    T fromString(String value);

    String asString(T value);

}
