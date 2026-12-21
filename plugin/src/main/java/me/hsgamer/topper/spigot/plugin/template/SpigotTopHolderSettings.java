package me.hsgamer.topper.spigot.plugin.template;

import me.hsgamer.hscore.common.CollectionUtils;
import me.hsgamer.topper.agent.update.UpdateAgent;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.manager.FilterManager;
import me.hsgamer.topper.template.topplayernumber.holder.NumberTopHolder;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.stream.Collectors;

public class SpigotTopHolderSettings extends NumberTopHolder.MapSettings {
    private final FilterManager filterManager;
    private final List<FilterManager.Filter> ignoreFilters;
    private final List<FilterManager.Filter> resetFilters;

    public SpigotTopHolderSettings(Map<String, Object> map) {
        super(map);
        filterManager = JavaPlugin.getPlugin(TopperPlugin.class).get(FilterManager.class);
        ignoreFilters = parseFilters(map, "ignore");
        resetFilters = parseFilters(map, "reset");
    }

    private List<FilterManager.Filter> parseFilters(Map<String, Object> map, String prefix) {
        List<FilterManager.Filter> filters = new ArrayList<>();
        CollectionUtils.createStringListFromObject(map.get(prefix + "-permission"), true)
                .stream()
                .filter(permission -> !permission.isEmpty())
                .map(permission -> filterManager.compile(FilterManager.DEFAULT_TYPE + ":" + permission))
                .filter(Objects::nonNull)
                .forEach(filters::add);
        CollectionUtils.createStringListFromObject(map.get(prefix + "-filter"), true)
                .stream()
                .map(filterManager::compile)
                .filter(Objects::nonNull)
                .forEach(filters::add);
        return filters;
    }

    public String defaultLine() {
        return Objects.toString(map.get("line"), null);
    }

    @Override
    public UpdateAgent.FilterResult filter(UUID uuid) {
        if (ignoreFilters.isEmpty() && resetFilters.isEmpty()) {
            return UpdateAgent.FilterResult.CONTINUE;
        }

        Set<FilterManager.State> resetStates = resetFilters.stream().map(filter -> filterManager.apply(uuid, filter)).collect(Collectors.toSet());
        if (resetStates.contains(FilterManager.State.TRUE)) {
            return UpdateAgent.FilterResult.RESET;
        }

        Set<FilterManager.State> ignoreStates = ignoreFilters.stream().map(filter -> filterManager.apply(uuid, filter)).collect(Collectors.toSet());
        if (ignoreStates.contains(FilterManager.State.TRUE)) {
            return UpdateAgent.FilterResult.SKIP;
        }

        if (resetStates.contains(FilterManager.State.FALSE) || ignoreStates.contains(FilterManager.State.FALSE)) {
            return UpdateAgent.FilterResult.CONTINUE;
        }

        return UpdateAgent.FilterResult.SKIP;
    }
}
