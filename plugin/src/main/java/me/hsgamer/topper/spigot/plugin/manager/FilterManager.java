package me.hsgamer.topper.spigot.plugin.manager;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class FilterManager implements Loadable {
    public static final String DEFAULT_TYPE = "permission";
    private final TopperPlugin plugin;
    private final Map<String, Set<BiFunction<UUID, String, State>>> filters = new HashMap<>();

    public FilterManager(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    public Runnable addFilter(BiFunction<UUID, String, State> filter, String... types) {
        Set<String> normalizedTypes = Arrays.stream(types)
                .map(type -> type.trim().toLowerCase(Locale.ROOT))
                .filter(type -> !type.isEmpty())
                .collect(Collectors.toSet());
        for (String type : normalizedTypes) {
            filters.computeIfAbsent(type, key -> new HashSet<>()).add(filter);
        }
        return () -> {
            for (String type : normalizedTypes) {
                Set<BiFunction<UUID, String, State>> typeFilters = filters.get(type);
                if (typeFilters != null) {
                    typeFilters.remove(filter);
                    if (typeFilters.isEmpty()) {
                        filters.remove(type);
                    }
                }
            }
        };
    }

    @Override
    @SuppressWarnings("deprecation")
    public void enable() {
        addFilter((uuid, permission) -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                return State.UNKNOWN;
            }
            return player.hasPermission(permission) ? State.TRUE : State.FALSE;
        }, DEFAULT_TYPE, "perm");

        addFilter((uuid, ignored) -> {
            String name = plugin.get(SpigotNameProvider.class).getName(uuid);
            if (name == null || name.isEmpty()) {
                return State.UNKNOWN;
            }
            return Bukkit.getBanList(BanList.Type.NAME).isBanned(name) ? State.TRUE : State.FALSE;
        }, "banned", "ban");
    }

    @Override
    public void disable() {
        filters.clear();
    }

    public Filter compile(String rawFilter) {
        if (rawFilter == null) {
            return null;
        }
        String filter = rawFilter.trim();
        if (filter.isEmpty()) {
            return null;
        }

        String type = DEFAULT_TYPE;
        String value = filter;
        int separator = filter.indexOf(':');
        if (separator > 0) {
            String candidateType = filter.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            if (filters.containsKey(candidateType)) {
                type = candidateType;
                value = filter.substring(separator + 1).trim();
            }
        } else {
            String candidateType = filter.toLowerCase(Locale.ROOT);
            if (filters.containsKey(candidateType)) {
                type = candidateType;
                value = "";
            }
        }
        return new Filter(type, value);
    }

    public State apply(UUID uuid, Filter filter) {
        if (filter == null) {
            return State.UNKNOWN;
        }

        Set<BiFunction<UUID, String, State>> typeFilters = filters.get(filter.type);
        if (typeFilters == null || typeFilters.isEmpty()) {
            return State.UNKNOWN;
        }

        boolean hasFalse = false;
        for (BiFunction<UUID, String, State> check : typeFilters) {
            State state = check.apply(uuid, filter.value);
            if (state == State.TRUE) {
                return State.TRUE;
            }
            if (state == State.FALSE) {
                hasFalse = true;
            }
        }
        return hasFalse ? State.FALSE : State.UNKNOWN;
    }

    public static final class Filter {
        private final String type;
        private final String value;

        private Filter(String type, String value) {
            this.type = type;
            this.value = value;
        }
    }

    public enum State {
        TRUE,
        FALSE,
        UNKNOWN
    }
}
