package dev.msky.pixelui.utils.settings;

import com.badlogic.gdx.utils.ObjectMap;
import dev.msky.pixelui.utils.Tools;
import dev.msky.pixelui.utils.settings.persistor.PropertiesFilePersistor;
import dev.msky.pixelui.utils.settings.validator.StringValueValidator;

import java.util.Properties;

public class SettingsManager {
    public static final String STRING_LIST_DELIMITER = ";";

    private final Properties properties;
    private final String settingsFile;
    private final ObjectMap<String, SettingsEntry<?>> entries;
    private final SettingsPersistor settingsPersistor;

    public SettingsManager(String path) {
        this(path, new PropertiesFilePersistor());
        this.init();
    }

    public SettingsManager(String path, SettingsPersistor settingsPersistor) {
        this.entries = new ObjectMap<>();
        this.properties = new Properties();
        this.settingsFile = Tools.Text.validString(path);
        this.settingsPersistor = settingsPersistor;
        this.init();
    }

    public void init() {
        settingsPersistor.loadSettings(settingsFile, properties);
        validateAllProperties();
        settingsPersistor.saveSettings(settingsFile, properties);
    }

    public Properties exportSettings() {
        Properties result = new Properties();
        String[] propertyNames = properties.keySet().toArray(new String[0]);
        for (String propertyName : propertyNames) {
            result.setProperty(propertyName, properties.getProperty(propertyName));
        }
        return result;
    }

    public void importSettings(Properties importFrom) {
        properties.clear();
        importFrom.forEach((key, value) -> properties.setProperty((String) key, (String) value));
        validateAllProperties();
    }

    public void addSetting(String name, String defaultValue) {
        addSetting(name, defaultValue, new StringValueValidator());
    }

    public <T> void addSetting(String name, T defaultValue, ValueValidator<T> valueValidator) {
        if (entries.get(name) == null) {
            SettingsEntry<T> settingsEntry = new SettingsEntry<>(name, defaultValue, valueValidator);
            entries.put(settingsEntry.name(), settingsEntry);
            if (properties.getProperty(settingsEntry.name()) == null) {
                properties.setProperty(settingsEntry.name(), valueValidator.asString(defaultValue));
            } else {
                validateProperty(settingsEntry.name());
            }
            settingsPersistor.saveSettings(settingsFile, properties);
        }
    }

    public void removeSettings(String name) {
        SettingsEntry<?> settingsEntry = entries.get(name);
        if (settingsEntry != null) {
            properties.remove(settingsEntry.name());
            entries.remove(settingsEntry.name());
            settingsPersistor.saveSettings(settingsFile, properties);
        }
    }

    public void setToDefault(String name) {
        SettingsEntry<?> settingsEntry = entries.get(name);
        if (settingsEntry != null) setDefault(settingsEntry);
    }

    private <T> void setDefault(SettingsEntry<T> settingsEntry) {
        set(settingsEntry.name(), settingsEntry.defaultValue());
    }

    public void setAllToDefault() {
        ObjectMap.Keys<String> keys = entries.keys();
        while (keys.hasNext()) setToDefault(keys.next());
    }

    private void validateAllProperties() {
        ObjectMap.Keys<String> keys = entries.keys();
        while (keys.hasNext()) validateProperty(keys.next());
    }

    private void validateProperty(String name) {
        SettingsEntry<?> settingsEntry = entries.get(name);
        if (settingsEntry != null) validateProperty(settingsEntry);
    }

    private <T> void validateProperty(SettingsEntry<T> settingsEntry) {
        String value = properties.getProperty(settingsEntry.name());
        if (!settingsEntry.valueValidator().isValueValid(value)) {
            properties.setProperty(settingsEntry.name(),
                    settingsEntry.valueValidator().asString(settingsEntry.defaultValue()));
        }
    }

    public <T> void set(String name, T value) {
        if (value == null) return;
        SettingsEntry<?> settingsEntry = entries.get(name);
        if (settingsEntry != null) setValue(typedEntry(settingsEntry), value);
    }

    @SuppressWarnings("unchecked")
    private <T> SettingsEntry<T> typedEntry(SettingsEntry<?> settingsEntry) {
        return (SettingsEntry<T>) settingsEntry;
    }

    private <T> void setValue(SettingsEntry<T> settingsEntry, T value) {
        String oldValue = properties.getProperty(settingsEntry.name());
        String encodedValue = settingsEntry.valueValidator().asString(value);
        if (encodedValue == null) return;
        properties.setProperty(settingsEntry.name(), encodedValue);
        validateProperty(settingsEntry);
        if (!properties.getProperty(settingsEntry.name()).equals(oldValue)) {
            settingsPersistor.saveSettings(settingsFile, properties);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String name) {
        SettingsEntry<?> settingsEntry = entries.get(name);
        if (settingsEntry == null) return null;
        return (T) settingsEntry.valueValidator().fromString(properties.getProperty(settingsEntry.name()));
    }

    public record SettingsEntry<T>(String name, T defaultValue, ValueValidator<T> valueValidator) {
        @Override
        public String toString() {
            return "SettingsEntry[" +
                    "tableName=" + name + ", " +
                    "defaultValue=" + defaultValue + ", " +
                    "validateFunction=" + valueValidator + ']';
        }
    }
}
