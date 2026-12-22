package me.hsgamer.topper.spigot.plugin.hook.paper;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.manager.FilterManager;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import org.bukkit.BanList;
import org.bukkit.Bukkit;

import java.lang.reflect.Method;
import java.util.UUID;

public class PaperHook implements Loadable {
    private static final BanList.Type PROFILE_BAN_TYPE = findProfileBanType();
    private static final Method CREATE_PROFILE_METHOD = findCreateProfileMethod();
    private static final Method IS_BANNED_METHOD = findIsBannedMethod();
    private final TopperPlugin plugin;
    private Runnable removeNameProvider;
    private Runnable removeProfileBanFilter;

    public PaperHook(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BanList.Type findProfileBanType() {
        try {
            return (BanList.Type) Enum.valueOf((Class<? extends Enum>) BanList.Type.class, "PROFILE");
        } catch (Exception e) {
            return null;
        }
    }

    private static Method findCreateProfileMethod() {
        if (PROFILE_BAN_TYPE == null) {
            return null;
        }
        try {
            return Bukkit.class.getMethod("createPlayerProfile", UUID.class);
        } catch (NoSuchMethodException e) {
            try {
                return Bukkit.class.getMethod("createProfile", UUID.class);
            } catch (NoSuchMethodException ignored) {
                return null;
            }
        }
    }

    private static Method findIsBannedMethod() {
        if (PROFILE_BAN_TYPE == null) {
            return null;
        }
        try {
            return BanList.class.getMethod("isBanned", Object.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static boolean isProfileBanAvailable() {
        return PROFILE_BAN_TYPE != null && CREATE_PROFILE_METHOD != null && IS_BANNED_METHOD != null;
    }

    @Override
    public void load() {
        if (PaperNameCache.isAvailable()) {
            plugin.getLogger().info("Using PaperMC's Cache for Name Provider");
            removeNameProvider = plugin.get(SpigotNameProvider.class).addNameProvider(new PaperNameCache());
        }
        if (isProfileBanAvailable()) {
            removeProfileBanFilter = plugin.get(FilterManager.class).addFilter(this::checkProfileBan, "banned", "ban");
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

    private FilterManager.State checkProfileBan(UUID uuid, String ignored) {
        try {
            Object profile = CREATE_PROFILE_METHOD.invoke(null, uuid);
            Object banList = Bukkit.getBanList(PROFILE_BAN_TYPE);
            return (Boolean) IS_BANNED_METHOD.invoke(banList, profile)
                    ? FilterManager.State.TRUE
                    : FilterManager.State.FALSE;
        } catch (Exception e) {
            return FilterManager.State.UNKNOWN;
        }
    }
}
