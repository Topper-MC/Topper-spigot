package me.hsgamer.topper.spigot.plugin.template;

import me.hsgamer.topper.template.nameprovider.NameProviderTemplate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SpigotNameProvider extends NameProviderTemplate<UUID> implements Listener {
    private static final Map<UUID, String> offlineCache = new ConcurrentHashMap<>();

    public SpigotNameProvider() {
        super(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                return player.getName();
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

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        offlineCache.put(player.getUniqueId(), player.getName());
    }
}
