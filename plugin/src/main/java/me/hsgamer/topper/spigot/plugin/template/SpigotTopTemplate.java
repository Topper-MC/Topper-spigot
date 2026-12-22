package me.hsgamer.topper.spigot.plugin.template;

import io.github.projectunified.craftconfig.bukkit.BukkitConfig;
import io.github.projectunified.minelib.scheduler.Scheduler;
import io.github.projectunified.minelib.scheduler.Task;
import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import io.github.projectunified.minelib.spigot.scheduler.async.AsyncScheduler;
import io.github.projectunified.minelib.spigot.scheduler.global.GlobalScheduler;
import me.hsgamer.topper.agent.core.AgentHolder;
import me.hsgamer.topper.agent.core.HolderEvent;
import me.hsgamer.topper.agent.core.Notifier;
import me.hsgamer.topper.query.simple.SimpleQueryDisplay;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.config.MainConfig;
import me.hsgamer.topper.spigot.plugin.manager.ValueProviderManager;
import me.hsgamer.topper.storage.core.DataStorage;
import me.hsgamer.topper.storage.flat.converter.NumberFlatValueConverter;
import me.hsgamer.topper.storage.flat.converter.UUIDFlatValueConverter;
import me.hsgamer.topper.storage.sql.config.SqlDatabaseConfig;
import me.hsgamer.topper.storage.sql.converter.NumberSqlValueConverter;
import me.hsgamer.topper.storage.sql.converter.UUIDSqlValueConverter;
import me.hsgamer.topper.storage.sql.core.SqlDatabaseSetting;
import me.hsgamer.topper.template.displaynumber.NumberDisplay;
import me.hsgamer.topper.template.displaynumber.TimeNumberDisplayFormatters;
import me.hsgamer.topper.template.storagesupplier.StorageSupplierTemplate;
import me.hsgamer.topper.template.topplayernumber.TopPlayerNumberTemplate;
import me.hsgamer.topper.template.topplayernumber.holder.NumberTopHolder;
import me.hsgamer.topper.value.core.ValueProvider;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.logging.Level;

public class SpigotTopTemplate extends TopPlayerNumberTemplate implements Loadable, Listener {
    static {
        TimeNumberDisplayFormatters.register();
    }

    private final TopperPlugin plugin;
    private final Notifier<SpigotHolderSupplier.NumberEntryEvent> numberEntryNotifier;

    public SpigotTopTemplate(TopperPlugin plugin) {
        super(new Settings() {
            @Override
            public Map<String, NumberTopHolder.Settings> holders() {
                return plugin.get(MainConfig.class).getHolders();
            }

            @Override
            public int taskSaveEntryPerTick() {
                return plugin.get(MainConfig.class).getTaskSaveEntryPerTick();
            }

            @Override
            public int taskUpdateEntryPerTick() {
                return plugin.get(MainConfig.class).getTaskUpdateEntryPerTick();
            }

            @Override
            public int taskUpdateMaxSkips() {
                return plugin.get(MainConfig.class).getTaskUpdateMaxSkips();
            }
        });
        this.plugin = plugin;
        this.numberEntryNotifier = new Notifier<>();
    }

    @Override
    public Function<String, DataStorage<UUID, Double>> getStorageSupplier() {
        return plugin.get(StorageSupplierTemplate.class)
                .getDataStorageSupplier(new StorageSupplierTemplate.Settings() {
                    @Override
                    public String storageType() {
                        return plugin.get(MainConfig.class).getStorageType();
                    }

                    @Override
                    public SqlDatabaseSetting databaseSetting() {
                        return new SqlDatabaseConfig("topper", new BukkitConfig(plugin, "database.yml"));
                    }

                    @Override
                    public File baseFolder() {
                        return new File(plugin.getDataFolder(), "top");
                    }
                })
                .getStorageSupplier(
                        new UUIDFlatValueConverter(),
                        new NumberFlatValueConverter<>(Number::doubleValue),
                        new UUIDSqlValueConverter("uuid"),
                        new NumberSqlValueConverter<>("value", true, Number::doubleValue)
                );
    }

    @Override
    public Optional<ValueProvider<UUID, Double>> createValueProvider(Map<String, Object> settings) {
        return plugin.get(ValueProviderManager.class).build(settings);
    }

    @Override
    public SimpleQueryDisplay<UUID, Double> createQueryDisplay(String name, NumberTopHolder.Settings settings) {
        return NumberDisplay.create(
                uuid -> uuid == null ? settings.displayNullName() : getName(uuid),
                uuid -> uuid == null ? settings.displayNullUuid() : uuid.toString(),
                settings::displayNullValue,
                settings::defaultValueDisplay
        );
    }

    @Override
    public Runnable bindTask(AgentHolder<UUID, Double> holder, Runnable runnable, NumberTopHolder.TaskType taskType, Map<String, Object> settings) {
        MainConfig mainConfig = plugin.get(MainConfig.class);
        switch (taskType) {
            case SET:
                return createTask(runnable, true, mainConfig.getTaskUpdateSetDelay());
            case STORAGE:
                return createTask(runnable, true, mainConfig.getTaskSaveDelay());
            case UPDATE: {
                boolean update = Optional.ofNullable(settings.get("async"))
                        .map(Object::toString)
                        .map(String::toLowerCase)
                        .map(Boolean::parseBoolean)
                        .orElse(false);
                return createTask(runnable, update, mainConfig.getTaskUpdateDelay());
            }
            default:
                return createTask(runnable, true, 20L);
        }
    }

    private Runnable createTask(Runnable runnable, boolean async, long delay) {
        Scheduler scheduler = async ? AsyncScheduler.get(plugin) : GlobalScheduler.get(plugin);
        Task task = scheduler.runTimer(runnable, delay, delay);
        return task::cancel;
    }

    @Override
    public void logWarning(String message, @Nullable Throwable throwable) {
        plugin.getLogger().log(Level.WARNING, message, throwable);
    }

    @Override
    public String getName(UUID uuid) {
        return plugin.get(SpigotNameProvider.class).getName(uuid);
    }

    @Override
    public void modifyNotifiers(NumberTopHolder holder) {
        holder.getHolderNotifier().addListener(holderEvent -> {
            if (holderEvent == HolderEvent.REGISTERED) {
                if (plugin.get(MainConfig.class).isLoadAllOfflinePlayers()) {
                    GlobalScheduler.get(plugin).run(() -> {
                        for (OfflinePlayer player : plugin.getServer().getOfflinePlayers()) {
                            holder.getOrCreateEntry(player.getUniqueId());
                        }
                    });
                } else {
                    GlobalScheduler.get(plugin).run(() -> {
                        for (Player player : plugin.getServer().getOnlinePlayers()) {
                            holder.getOrCreateEntry(player.getUniqueId());
                        }
                    });
                }
            }
        });
        holder.getEntryNotifier().addListener(event -> numberEntryNotifier.fire(
                new SpigotHolderSupplier.NumberEntryEvent(holder.getName(), event.kind, event.entry.getKey(), event.oldValue, event.newValue)
        ));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        getTopManager().create(event.getPlayer().getUniqueId());
    }

    public Notifier<SpigotHolderSupplier.NumberEntryEvent> getNumberEntryNotifier() {
        return numberEntryNotifier;
    }
}
