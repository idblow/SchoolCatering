package ru.kr.schoolcatering.tools;

import java.util.Locale;
import java.util.ResourceBundle;

public class LocaleManager {

    private static Locale currentLocale = new Locale("ru", "RU");
    private static ResourceBundle bundle;

    public static final Locale RUSSIAN = new Locale("ru", "RU");
    public static final Locale ENGLISH = new Locale("en", "US");
    public static final Locale TURKISH = new Locale("tr", "TR");

    static {
        loadBundle();
    }

    private static void loadBundle() {
        bundle = ResourceBundle.getBundle("ru.kr.schoolcatering.messages", currentLocale);
    }

    public static void setLocale(Locale locale) {
        currentLocale = locale;
        loadBundle();
        Locale.setDefault(currentLocale);
    }

    public static String getString(String key) {
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            return key;
        }
    }

    public static ResourceBundle getBundle() {
        return bundle;
    }

    public static Locale getCurrentLocale() {
        return currentLocale;
    }
}