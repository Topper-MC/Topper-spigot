package me.hsgamer.topper.spigot.plugin.manager;

import dev.faststats.FastStatsContext;
import dev.faststats.bukkit.FastStatsBukkit;
import dev.faststats.data.Metric;
import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.spigot.plugin.TopperPlugin;
import me.hsgamer.topper.spigot.plugin.template.SpigotTopTemplate;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SingleLineChart;

public class MetricsManager implements Loadable {
    private final TopperPlugin plugin;
    private Metrics bstatsMetrics;
    private FastStatsContext fastStatsMetrics;

    public MetricsManager(TopperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        bstatsMetrics = new Metrics(plugin, 14938);
        bstatsMetrics.addCustomChart(new SingleLineChart("holders", () -> plugin.get(SpigotTopTemplate.class).getTopManager().getHolderNames().size()));

        fastStatsMetrics = FastStatsBukkit.builder(plugin)
                .token("314aeec477ff85ca7e547c506bebf24b")
                .metrics(factory -> factory.addMetric(Metric.number("holders", () -> plugin.get(SpigotTopTemplate.class).getTopManager().getHolderNames().size())).create())
                .build();
        fastStatsMetrics.ready();
    }

    @Override
    public void disable() {
        bstatsMetrics.shutdown();
        fastStatsMetrics.shutdown();
    }
}
