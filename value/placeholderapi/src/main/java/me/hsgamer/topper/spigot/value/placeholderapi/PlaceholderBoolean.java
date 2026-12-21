package me.hsgamer.topper.spigot.value.placeholderapi;

import me.clip.placeholderapi.PlaceholderAPIPlugin;

public final class PlaceholderBoolean {
    private PlaceholderBoolean() {
    }

    public static Boolean parse(String value) {
        if (value == null) {
            return null;
        }
        if (value.equalsIgnoreCase(PlaceholderAPIPlugin.booleanTrue())) {
            return true;
        }
        if (value.equalsIgnoreCase(PlaceholderAPIPlugin.booleanFalse())) {
            return false;
        }
        return null;
    }
}
