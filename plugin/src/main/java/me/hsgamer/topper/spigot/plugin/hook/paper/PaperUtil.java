package me.hsgamer.topper.spigot.plugin.hook.paper;

import org.bukkit.Bukkit;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;

@SuppressWarnings({"JavaLangInvokeHandleSignature"})
public final class PaperUtil {
    private static final MethodHandle CREATE_PAPER_PROFILE_METHOD;
    private static final MethodHandle COMPLETE_FROM_CACHE_METHOD;
    private static final MethodHandle GET_NAME_METHOD;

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
    }

    private PaperUtil() {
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
}
