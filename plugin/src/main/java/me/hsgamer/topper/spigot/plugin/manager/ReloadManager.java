package me.hsgamer.topper.spigot.plugin.manager;

import io.github.projectunified.minelib.spigot.plugin.base.Loadable;
import me.hsgamer.topper.agent.core.Notifier;

public class ReloadManager implements Loadable {
    private final Notifier<Stage> notifier = new Notifier<>();

    public Notifier<Stage> getNotifier() {
        return notifier;
    }

    public enum Stage {
        BEFORE_RELOAD,
        RELOAD,
        AFTER_RELOAD
    }
}
