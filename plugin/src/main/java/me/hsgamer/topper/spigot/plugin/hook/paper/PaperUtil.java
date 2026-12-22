package me.hsgamer.topper.spigot.plugin.hook.paper;

import org.bukkit.BanList;
import org.bukkit.Bukkit;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;

@SuppressWarnings({"JavaLangInvokeHandleSignature", "unchecked", "rawtypes"})
public final class PaperUtil {
    private static final MethodHandle CREATE_PAPER_PROFILE_METHOD;
    private static final MethodHandle COMPLETE_FROM_CACHE_METHOD;
    private static final MethodHandle GET_NAME_METHOD;
    private static final BanList.Type PROFILE_BAN_TYPE;
    private static final MethodHandle CREATE_PLAYER_PROFILE_METHOD;
    private static final MethodHandle IS_BANNED_METHOD;

    static {
        MethodHandle createPaperProfile = null;
        MethodHandle completeFromCache = null;
        MethodHandle getName = null;
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Class<?> paperProfileClass = Class.forName("com.destroystokyo.paper.profile.PlayerProfile");
            completeFromCache = lookup.findVirtual(paperProfileClass, "completeFromCache", MethodType.methodType(boolean.class));
            getName = lookup.findVirtual(paperProfileClass, "getName", MethodType.methodType(String.class));
            createPaperProfile = lookup.findStatic(Bukkit.class, "createProfile", MethodType.methodType(paperProfileClass, UUID.class));
        } catch (Throwable ignored) {
        }
        CREATE_PAPER_PROFILE_METHOD = createPaperProfile;
        COMPLETE_FROM_CACHE_METHOD = completeFromCache;
        GET_NAME_METHOD = getName;

        BanList.Type profileBanType = findProfileBanType();
        PROFILE_BAN_TYPE = profileBanType;
        MethodHandle createPlayerProfile = null;
        MethodHandle isBanned = null;
        if (profileBanType != null) {
            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                Class<?> profileClass = Class.forName("org.bukkit.profile.PlayerProfile");
                createPlayerProfile = lookup.findStatic(
                        Bukkit.class,
                        "createPlayerProfile",
                        MethodType.methodType(profileClass, UUID.class)
                );
                isBanned = lookup.findVirtual(
                        BanList.class,
                        "isBanned",
                        MethodType.methodType(boolean.class, Object.class)
                );
            } catch (Throwable ignored) {
            }
        }
        CREATE_PLAYER_PROFILE_METHOD = createPlayerProfile;
        IS_BANNED_METHOD = isBanned;
    }

    private PaperUtil() {
    }

    private static BanList.Type findProfileBanType() {
        try {
            return (BanList.Type) Enum.valueOf((Class<? extends Enum>) BanList.Type.class, "PROFILE");
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isNameCacheAvailable() {
        return CREATE_PAPER_PROFILE_METHOD != null && COMPLETE_FROM_CACHE_METHOD != null && GET_NAME_METHOD != null;
    }

    public static String getCachedName(UUID uuid) {
        if (!isNameCacheAvailable()) {
            return null;
        }
        try {
            Object profile = CREATE_PAPER_PROFILE_METHOD.invoke(uuid);
            COMPLETE_FROM_CACHE_METHOD.invoke(profile);
            String name = (String) GET_NAME_METHOD.invoke(profile);
            return name != null && !name.isEmpty() ? name : null;
        } catch (Throwable e) {
            return null;
        }
    }

    public static boolean isProfileBanAvailable() {
        return PROFILE_BAN_TYPE != null && CREATE_PLAYER_PROFILE_METHOD != null && IS_BANNED_METHOD != null;
    }

    public static Boolean isProfileBanned(UUID uuid) {
        if (!isProfileBanAvailable()) {
            return null;
        }
        try {
            Object profile = CREATE_PLAYER_PROFILE_METHOD.invoke(uuid);
            Object banList = Bukkit.getBanList(PROFILE_BAN_TYPE);
            return (Boolean) IS_BANNED_METHOD.invoke(banList, profile);
        } catch (Throwable e) {
            return null;
        }
    }
}
