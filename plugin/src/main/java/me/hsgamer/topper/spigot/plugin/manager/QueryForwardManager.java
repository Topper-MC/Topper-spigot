package me.hsgamer.topper.spigot.plugin.manager;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.query.core.QueryResult;
import me.hsgamer.topper.query.forward.QueryForward;
import me.hsgamer.topper.query.forward.QueryForwardContext;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotTopTemplate;
import me.hsgamer.topper.spigot.query.forward.plugin.PluginContext;
import me.hsgamer.topper.template.topplayernumber.holder.NumberTopHolder;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.BiFunction;

public class QueryForwardManager extends QueryForward<UUID, QueryForwardContext<UUID>> implements Loadable {
    private final TopperPlugin plugin;

    public QueryForwardManager(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        addContext(new PluginTopQueryForwardContext() {
            @Override
            public Plugin getPlugin() {
                return plugin;
            }

            @Override
            public String getName() {
                return NumberTopHolder.GROUP;
            }

            @Override
            public BiFunction<UUID, @NotNull String, @NotNull QueryResult> getQuery() {
                return plugin.get(SpigotTopTemplate.class).getTopQueryManager();
            }
        });
    }

    @Override
    public void disable() {
        clearContexts();
        clearForwarders();
    }

    public interface PluginTopQueryForwardContext extends QueryForwardContext<UUID>, PluginContext {
    }
}
