package me.hsgamer.topper.spigot.plugin.config.converter;

import io.github.projectunified.craftconfig.annotation.converter.Converter;
import me.hsgamer.hscore.common.MapUtils;
import me.hsgamer.topper.spigot.plugin.template.SpigotTopHolderSettings;

public class HolderConverter implements Converter {
    @Override
    public Object convert(Object raw) {
        return MapUtils.castOptionalStringObjectMap(raw).map(SpigotTopHolderSettings::new).orElse(null);
    }

    @Override
    public Object convertToRaw(Object value) {
        if (value instanceof SpigotTopHolderSettings) {
            return ((SpigotTopHolderSettings) value).map();
        }
        return null;
    }
}
