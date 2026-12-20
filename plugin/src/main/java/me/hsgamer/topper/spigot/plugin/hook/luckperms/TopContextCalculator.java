package me.hsgamer.topper.spigot.plugin.hook.luckperms;

import me.hsgamer.hscore.common.CachedValue;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotHolderSupplier;
import me.hsgamer.topper.template.holdersupplier.HolderGroup;
import net.luckperms.api.context.ContextCalculator;
import net.luckperms.api.context.ContextConsumer;
import net.luckperms.api.context.ContextSet;
import net.luckperms.api.context.ImmutableContextSet;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TopContextCalculator implements ContextCalculator<Player> {
    private final CachedValue<ContextCache> cache;

    public TopContextCalculator(TopperPlugin plugin) {
        this.cache = new CachedValue<ContextCache>() {
            @Override
            public ContextCache generate() {
                Map<String, HolderGroup<?>> providerMap = plugin.get(SpigotHolderSupplier.class).getGroupMap();
                List<HolderContext> holderContexts = new ArrayList<>();
                ImmutableContextSet.Builder potentialContextBuilder = ImmutableContextSet.builder();
                for (Map.Entry<String, HolderGroup<?>> entry : providerMap.entrySet()) {
                    String groupName = entry.getKey();
                    HolderGroup<?> group = entry.getValue();
                    for (String holder : group.getHolderNames()) {
                        String contextKey = String.join("_", groupName, "rank", holder);
                        holderContexts.add(new HolderContext(group, holder, contextKey));
                        for (int i = 1; i <= 10; i++) {
                            potentialContextBuilder.add(contextKey, Integer.toString(i));
                        }
                    }
                }
                return new ContextCache(holderContexts, potentialContextBuilder.build());
            }
        };
    }

    public void clearCache() {
        this.cache.clearCache();
    }

    @Override
    public void calculate(@NotNull Player player, @NotNull ContextConsumer contextConsumer) {
        for (HolderContext holderContext : cache.get().holderContexts) {
            int snapshotIndex = holderContext.group.get(holderContext.holder, SpigotHolderSupplier.NUMBER_FETCHER).getSnapshotIndex(player.getUniqueId());
            if (snapshotIndex < 0) continue;
            contextConsumer.accept(holderContext.contextKey, Integer.toString(snapshotIndex + 1));
        }
    }

    @Override
    public @NotNull ContextSet estimatePotentialContexts() {
        return cache.get().potentialContexts;
    }

    private static class HolderContext {
        final HolderGroup<?> group;
        final String holder;
        final String contextKey;

        HolderContext(HolderGroup<?> group, String holder, String contextKey) {
            this.group = group;
            this.holder = holder;
            this.contextKey = contextKey;
        }
    }

    private static class ContextCache {
        final List<HolderContext> holderContexts;
        final ContextSet potentialContexts;

        ContextCache(List<HolderContext> holderContexts, ContextSet potentialContexts) {
            this.holderContexts = holderContexts;
            this.potentialContexts = potentialContexts;
        }
    }
}
