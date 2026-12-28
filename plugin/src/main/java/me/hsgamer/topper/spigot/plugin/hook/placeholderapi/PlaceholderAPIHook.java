package me.hsgamer.topper.spigot.plugin.hook.placeholderapi;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.query.forward.QueryForwardContext;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.manager.FilterManager;
import me.hsgamer.topper.spigot.plugin.manager.ValueProviderManager;
import me.hsgamer.topper.spigot.plugin.manager.QueryForwardManager;
import me.hsgamer.topper.spigot.plugin.util.ParseUtil;
import me.hsgamer.topper.spigot.query.forward.placeholderapi.PlaceholderQueryForwarder;
import me.hsgamer.topper.spigot.value.placeholderapi.PlaceholderBoolean;
import me.hsgamer.topper.spigot.value.placeholderapi.PlaceholderValueProvider;
import me.hsgamer.topper.value.core.ValueWrapper;
import me.hsgamer.topper.value.string.StringDeformatters;
import org.bukkit.Bukkit;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class PlaceholderAPIHook implements Loadable {
    private final TopperPlugin plugin;
    private final PlaceholderQueryForwarder<QueryForwardContext<UUID>> queryForwarder;
    private Runnable removeFilter;

    public PlaceholderAPIHook(TopperPlugin plugin) {
        this.plugin = plugin;
        this.queryForwarder = new PlaceholderQueryForwarder<>(plugin);
    }

    @Override
    public void load() {
        plugin.get(ValueProviderManager.class).register(map -> {
            String placeholder = Optional.ofNullable(map.get("placeholder")).map(Object::toString).orElse("");
            boolean isOnlineOnly = Optional.ofNullable(map.get("online"))
                    .map(Object::toString)
                    .map(String::toLowerCase)
                    .map(Boolean::parseBoolean)
                    .orElse(true);
            return new PlaceholderValueProvider(placeholder, isOnlineOnly)
                    .thenApply(StringDeformatters.deformatterOrIdentity(map))
                    .thenApply(ParseUtil::parsePlaceholderNumber)
                    .beforeApply(Bukkit::getOfflinePlayer);
        }, "placeholderapi", "placeholder", "papi");
        plugin.get(QueryForwardManager.class).addForwarder(queryForwarder);
        removeFilter = plugin.get(FilterManager.class).addFilter(this::checkCondition, "placeholderapi", "placeholder", "papi");
    }

    @Override
    public void disable() {
        queryForwarder.unregister();
        if (removeFilter != null) {
            removeFilter.run();
            removeFilter = null;
        }
    }

    private FilterManager.State checkCondition(UUID uuid, String condition) {
        String placeholder = condition.trim();
        boolean negate = false;
        if (placeholder.startsWith("~") || placeholder.startsWith("-") || placeholder.startsWith("!")) {
            negate = true;
            placeholder = placeholder.substring(1).trim();
        }
        if (placeholder.isEmpty()) {
            return FilterManager.State.UNKNOWN;
        }

        AtomicReference<ValueWrapper<String>> result = new AtomicReference<>();
        new PlaceholderValueProvider(placeholder, false).accept(Bukkit.getOfflinePlayer(uuid), result::set);
        ValueWrapper<String> wrapper = result.get();
        if (wrapper == null || !wrapper.isHandled() || wrapper.value == null) {
            return FilterManager.State.UNKNOWN;
        }

        String actual = wrapper.value.trim();
        Boolean value = PlaceholderBoolean.parse(actual);
        if (value == null) {
            return FilterManager.State.UNKNOWN;
        }
        return value != negate ? FilterManager.State.TRUE : FilterManager.State.FALSE;
    }
}
