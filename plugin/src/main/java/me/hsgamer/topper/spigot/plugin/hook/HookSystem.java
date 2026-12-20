package me.hsgamer.topper.spigot.plugin.hook;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.hook.lastloginapi.LastLoginAPIHook;
import me.hsgamer.topper.spigot.plugin.hook.luckperms.LuckPermsHook;
import me.hsgamer.topper.spigot.plugin.hook.miniplaceholders.MiniPlaceholdersHook;
import me.hsgamer.topper.spigot.plugin.hook.paper.PaperHook;
import me.hsgamer.topper.spigot.plugin.hook.placeholderapi.PlaceholderAPIHook;

import java.util.ArrayList;
import java.util.List;

public class HookSystem implements Loadable {
    private final TopperPlugin instance;
    private final List<Loadable> hooks = new ArrayList<>();

    public HookSystem(TopperPlugin instance) {
        this.instance = instance;
    }

    private boolean isPluginLoaded(String pluginName) {
        return instance.getServer().getPluginManager().getPlugin(pluginName) != null;
    }

    private void registerHooks() {
        if (isPluginLoaded("PlaceholderAPI")) {
            hooks.add(new PlaceholderAPIHook(instance));
        }
        if (isPluginLoaded("MiniPlaceholders")) {
            hooks.add(new MiniPlaceholdersHook(instance));
        }
        if (isPluginLoaded("LuckPerms")) {
            hooks.add(new LuckPermsHook(instance));
        }
        if (isPluginLoaded("LastLoginAPI")) {
            hooks.add(new LastLoginAPIHook(instance));
        }
        hooks.add(new PaperHook(instance));
    }

    @Override
    public void load() {
        registerHooks();
        hooks.forEach(Loadable::load);
    }

    @Override
    public void enable() {
        hooks.forEach(Loadable::enable);
    }

    @Override
    public void disable() {
        hooks.forEach(Loadable::disable);
    }

    public void reload() {
        hooks.forEach(loadable -> {
            if (loadable instanceof HookReloadable) {
                ((HookReloadable) loadable).reload();
            }
        });
    }
}
