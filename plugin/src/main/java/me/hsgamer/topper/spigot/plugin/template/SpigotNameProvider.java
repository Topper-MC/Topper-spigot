package me.hsgamer.topper.spigot.plugin.template;

import me.hsgamer.topper.template.nameprovider.NameProviderTemplate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SpigotNameProvider extends NameProviderTemplate<UUID> {
    private static final Map<UUID, String> offlineCache = new ConcurrentHashMap<>();

    public SpigotNameProvider() {
        super(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                String name = player.getName();
                offlineCache.put(uuid, name);
                return name;
            }
            String offlineName = offlineCache.get(uuid);
            if (offlineName != null) {
                return offlineName;
            }
            offlineName = Bukkit.getOfflinePlayer(uuid).getName();
            if (offlineName != null) {
                offlineCache.put(uuid, offlineName);
            }
            return offlineName;
        });
    }
}
