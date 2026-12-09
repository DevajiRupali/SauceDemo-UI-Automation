package com.qa.saucedemo.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Reads src/test/resources/config.properties.
 * Lookup order: -Dkey=value  ->  environment variable APP_<KEY>  ->  config.properties
 * (so CI or a developer can override anything without editing the file).
 */
public final class ConfigReader {

    private static Properties props;

    private ConfigReader() {}

    private static synchronized void load() {
        if (props != null) return;
        props = new Properties();
        try (FileInputStream in = new FileInputStream("src/test/resources/config.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Cannot read config.properties", e);
        }
    }

    public static String get(String key) {
        String v = get(key, null);
        if (v == null) throw new RuntimeException("Missing config: " + key);
        return v;
    }

    public static String get(String key, String def) {
        load();
        String v = System.getProperty(key);
        if (v == null) v = System.getenv("APP_" + key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase());
        if (v == null) v = props.getProperty(key);
        return (v == null || v.isBlank()) ? def : v.trim();
    }

    public static int getInt(String key, int def) {
        return Integer.parseInt(get(key, String.valueOf(def)));
    }

    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key, "false"));
    }
}
