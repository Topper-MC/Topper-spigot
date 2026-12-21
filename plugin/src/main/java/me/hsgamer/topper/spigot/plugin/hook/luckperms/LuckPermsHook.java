package me.hsgamer.topper.spigot.plugin.hook.luckperms;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.hook.HookReloadable;
import me.hsgamer.topper.spigot.plugin.manager.FilterManager;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedPermissionData;
import net.luckperms.api.model.user.User;

public class LuckPermsHook implements Loadable, HookReloadable {
    private final TopperPlugin instance;
    private Runnable disableRunnable;
    private Runnable reloadRunnable;

    public LuckPermsHook(TopperPlugin instance) {
        this.instance = instance;
    }

    @Override
    public void enable() {
        LuckPerms api = LuckPermsProvider.get();
        TopContextCalculator contextCalculator = new TopContextCalculator(instance);
        api.getContextManager().registerCalculator(contextCalculator);
        Runnable removeFilter = instance.get(FilterManager.class).addFilter((uuid, permission) -> {
            User user = api.getUserManager().getUser(uuid);
            if (user == null) {
                return FilterManager.State.UNKNOWN;
            }
            CachedPermissionData permissionData = user.getCachedData().getPermissionData();
            return permissionData.checkPermission(permission).asBoolean() ? FilterManager.State.TRUE : FilterManager.State.FALSE;
        }, FilterManager.DEFAULT_TYPE);
        disableRunnable = () -> {
            api.getContextManager().unregisterCalculator(contextCalculator);
            removeFilter.run();
        };
        reloadRunnable = contextCalculator::clearCache;
    }

    @Override
    public void disable() {
        if (disableRunnable != null) {
            disableRunnable.run();
            disableRunnable = null;
        }
    }

    @Override
    public void reload() {
        if (reloadRunnable != null) {
            reloadRunnable.run();
        }
    }
}
