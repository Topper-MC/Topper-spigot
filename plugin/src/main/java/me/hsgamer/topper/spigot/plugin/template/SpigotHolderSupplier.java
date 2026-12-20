package me.hsgamer.topper.spigot.plugin.template;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.agent.core.EntryEvent;
import me.hsgamer.topper.agent.core.Notifier;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.template.holdersupplier.HolderGroup;
import me.hsgamer.topper.template.holdersupplier.HolderSupplierTemplate;
import me.hsgamer.topper.template.topplayernumber.holder.NumberTopHolder;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public class SpigotHolderSupplier extends HolderSupplierTemplate implements Loadable {
    public static final Supplier<NumberFetcher> NUMBER_FETCHER = () -> {
        throw new UnsupportedOperationException("This holder doesn't support NumberFetcher");
    };
    public static final Supplier<Notifier<NumberEntryEvent>> NUMBER_ENTRY_EVENT_NOTIFIER = () -> {
        throw new UnsupportedOperationException("This group doesn't support NumberEntryEvent");
    };
    private final TopperPlugin plugin;

    public SpigotHolderSupplier(TopperPlugin plugin) {
        this.plugin = plugin;
        addGroup(NumberTopHolder.GROUP, new HolderGroup<NumberTopHolder>() {
            @Override
            public List<String> getHolderNames() {
                return Collections.emptyList();
            }

            @Override
            protected Optional<NumberTopHolder> getHolder(String name) {
                return Optional.empty();
            }
        });
    }

    @Override
    public void enable() {
        addGroup(NumberTopHolder.GROUP, new HolderGroup<NumberTopHolder>() {
            {
                register(SpigotHolderSupplier.NUMBER_FETCHER, holder -> new SpigotHolderSupplier.NumberFetcher() {
                    @Override
                    public Double getValue(UUID uuid) {
                        return holder.getOrCreateEntry(uuid).getValue();
                    }

                    @Override
                    public String getName(UUID uuid) {
                        return plugin.get(SpigotNameProvider.class).getName(uuid);
                    }

                    @Override
                    public int getSnapshotIndex(UUID uuid) {
                        return holder.getSnapshotAgent().getSnapshotIndex(uuid);
                    }
                });
                register(SpigotHolderSupplier.NUMBER_ENTRY_EVENT_NOTIFIER, () -> plugin.get(SpigotTopTemplate.class).getNumberEntryNotifier());
            }

            @Override
            public List<String> getHolderNames() {
                return plugin.get(SpigotTopTemplate.class).getTopManager().getHolderNames();
            }

            @Override
            protected Optional<NumberTopHolder> getHolder(String name) {
                return plugin.get(SpigotTopTemplate.class).getTopManager().getHolder(name);
            }
        });
    }

    @Override
    public void disable() {
        clear();
    }

    public interface NumberFetcher {
        default Double getValue(UUID uuid) {
            return null;
        }

        default String getName(UUID uuid) {
            return null;
        }

        default int getSnapshotIndex(UUID uuid) {
            return -1;
        }
    }

    public static class NumberEntryEvent {
        public final String holder;
        public final EntryEvent.Kind kind;
        public final UUID uuid;
        public final @Nullable Double oldValue;
        public final @Nullable Double value;

        public NumberEntryEvent(String holder, EntryEvent.Kind kind, UUID uuid, @Nullable Double oldValue, @Nullable Double value) {
            this.holder = holder;
            this.kind = kind;
            this.uuid = uuid;
            this.oldValue = oldValue;
            this.value = value;
        }
    }
}
