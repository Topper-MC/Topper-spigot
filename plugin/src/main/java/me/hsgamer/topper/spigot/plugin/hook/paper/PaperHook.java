package me.hsgamer.topper.spigot.plugin.hook.paper;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.manager.FilterManager;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import org.bukkit.Bukkit;

public class PaperHook implements Loadable {
    private final TopperPlugin plugin;
    private Runnable removeNameProvider;
    private Runnable removeProfileBanFilter;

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
        if (PaperUtil.isProfileBanAvailable()) {
            plugin.getLogger().info("Using PaperMC's Ban List for Ban Check");
            removeProfileBanFilter = plugin.get(FilterManager.class).addFilter((uuid, ignored) -> {
                Boolean banned = PaperUtil.isProfileBanned(uuid);
                if (banned == null) {
                    return FilterManager.State.UNKNOWN;
                }
                return banned ? FilterManager.State.TRUE : FilterManager.State.FALSE;
            }, "banned", "ban");
        }
    }

    @Override
    public void disable() {
        if (removeNameProvider != null) {
            removeNameProvider.run();
            removeNameProvider = null;
        }
        if (removeProfileBanFilter != null) {
            removeProfileBanFilter.run();
            removeProfileBanFilter = null;
        }
    }
}
