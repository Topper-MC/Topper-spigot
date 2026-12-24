package me.hsgamer.topper.spigot.plugin.manager;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import me.hsgamer.topper.template.filterevaluator.FilterEvaluator;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class FilterManager extends FilterEvaluator<UUID> implements Loadable {
    public static final String DEFAULT_TYPE = "permission";
    private final TopperPlugin plugin;

    public FilterManager(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        addFilter((uuid, permission) -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                return State.UNKNOWN;
            }
            return player.hasPermission(permission) ? State.TRUE : State.FALSE;
        }, DEFAULT_TYPE, "perm");

        addFilter((uuid, ignored) -> {
            String name = plugin.get(SpigotNameProvider.class).getName(uuid);
            if (name == null || name.isEmpty()) {
                return State.UNKNOWN;
            }
            return Bukkit.getBanList(BanList.Type.NAME).isBanned(name) ? State.TRUE : State.FALSE;
        }, "banned", "ban");

        addFilter((uuid, ignored) -> {
            OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
            return player.isOp() ? State.TRUE : State.FALSE;
        }, "opped", "op", "operator");
    }

    @Override
    public void disable() {
        clear();
    }
}
