package me.hsgamer.topper.spigot.plugin;

import io.github.projectunified.craftcommand.bukkit.BukkitCommandManager;
import io.github.projectunified.craftconfig.bukkit.BukkitConfig;
import io.github.projectunified.craftconfig.proxy.ConfigGenerator;
import io.github.projectunified.craftdatabase.Setting;
import io.github.projectunified.craftdatabase.client.sql.SqlClient;
import io.github.projectunified.craftdatabase.client.sql.java.JavaSqlClient;
import io.github.projectunified.minelib.spigot.plugin.base.BasePlugin;
import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.hscore.bukkit.utils.MessageUtils;
import me.hsgamer.hscore.checker.spigotmc.SpigotVersionChecker;
import me.hsgamer.topper.spigot.plugin.command.GetTopListCommand;
import me.hsgamer.topper.spigot.plugin.command.ReloadCommand;
import me.hsgamer.topper.spigot.plugin.config.MainConfig;
import me.hsgamer.topper.spigot.plugin.config.MessageConfig;
import me.hsgamer.topper.spigot.plugin.hook.HookSystem;
import me.hsgamer.topper.spigot.plugin.listener.JoinListener;
import me.hsgamer.topper.spigot.plugin.manager.MetricsManager;
import me.hsgamer.topper.spigot.plugin.manager.PermissionCheckManager;
import me.hsgamer.topper.spigot.plugin.manager.ReloadManager;
import me.hsgamer.topper.spigot.plugin.manager.ValueProviderManager;
import me.hsgamer.topper.spigot.plugin.template.SpigotHolderSupplier;
import me.hsgamer.topper.spigot.plugin.template.SpigotNameProvider;
import me.hsgamer.topper.spigot.plugin.template.SpigotQueryForwardManager;
import me.hsgamer.topper.spigot.plugin.template.SpigotTopTemplate;
import me.hsgamer.topper.spigot.template.storagesupplier.SpigotStorageSupplierTemplate;
import org.bukkit.command.Command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;

public class TopperPlugin extends BasePlugin {
    @Override
    protected List<Object> getComponents() {
        return Arrays.asList(
                ConfigGenerator.newInstance(MainConfig.class, new BukkitConfig(this)),
                ConfigGenerator.newInstance(MessageConfig.class, new BukkitConfig(this, "messages.yml")),

                new ValueProviderManager(),
                new PermissionCheckManager(),

                new ReloadManager(),
                new HookSystem(this),

                new SpigotStorageSupplierTemplate() {
                    @Override
                    public SqlClient<?> getSqlClient(Setting setting) {
                        return new JavaSqlClient(setting);
                    }
                },
                new SpigotTopTemplate(this),
                new SpigotNameProvider(),
                new SpigotQueryForwardManager(this),
                new SpigotHolderSupplier(this),

                new Permissions(this),
                new ReloadCommand(this),
                new GetTopListCommand(this),
                new JoinListener(this),

                new MetricsManager(this)
        );
    }

    @Override
    protected List<Loadable> getHandlers() {
        return Collections.singletonList(
                new Loadable() {
                    private final BukkitCommandManager bukkitCommandManager = new BukkitCommandManager(TopperPlugin.this);

                    @Override
                    public void enable() {
                        getAll(Command.class).forEach(bukkitCommandManager::register);
                        bukkitCommandManager.syncCommand();
                    }

                    @Override
                    public void disable() {
                        bukkitCommandManager.unregisterAll();
                    }
                }
        );
    }

    @Override
    public void load() {
        MessageUtils.setPrefix(get(MessageConfig.class)::getPrefix);
    }

    @Override
    public void enable() {
        if (getDescription().getVersion().contains("SNAPSHOT")) {
            getLogger().warning("You are using the development version");
            getLogger().warning("This is not ready for production");
            getLogger().warning("Use in your own risk");
        } else {
            new SpigotVersionChecker(101325).getVersion().whenComplete((output, throwable) -> {
                if (throwable != null) {
                    getLogger().log(Level.WARNING, "Failed to check spigot version", throwable);
                } else if (output != null) {
                    if (this.getDescription().getVersion().equalsIgnoreCase(output)) {
                        getLogger().info("You are using the latest version");
                    } else {
                        getLogger().warning("There is an available update");
                        getLogger().warning("New Version: " + output);
                    }
                }
            });
        }
    }
}
