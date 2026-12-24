package me.hsgamer.topper.spigot.plugin.hook.paper;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import org.bukkit.Bukkit;

public class PaperHook implements Loadable {
    private final TopperPlugin plugin;
    private Runnable removeNameProvider;

    public PaperHook(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void load() {
        if (PaperUtil.isNameCacheAvailable()) {
            plugin.getLogger().info("Using PaperMC's Cache for Name Provider");
            removeNameProvider = plugin.get(SpigotNameProvider.class).addNameProvider(uuid -> {
                if (Bukkit.getPlayer(uuid) != null) return null;
                return PaperUtil.getCachedName(uuid);
            });
        }
    }

    @Override
    public void disable() {
        if (removeNameProvider != null) {
            removeNameProvider.run();
            removeNameProvider = null;
        }
    }
}
