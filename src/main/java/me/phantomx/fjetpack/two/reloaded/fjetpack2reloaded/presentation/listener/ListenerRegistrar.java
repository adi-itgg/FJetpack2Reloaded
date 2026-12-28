package me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.presentation.listener;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.application.Log;
import me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.application.port.BukkitListener;
import me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.application.port.MessageSink;
import me.phantomx.fjetpack.two.reloaded.fjetpack2reloaded.di.BeanScopeWrapper;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registers every {@link BukkitListener} of the plugin.
 * <p>
 * The list is explicit rather than discovered from the container: a listener that is not on it is a
 * bug that a test can see (see {@code ListenerRegistrationTest}), while a container lookup would
 * happily register anything that happens to implement the interface, including a test double.
 * <p>
 * Uses {@link PluginManager#registerEvents} directly instead of the port's default method so a test
 * can observe the registration without a running server.
 */
@Singleton
public class ListenerRegistrar {

    private BeanScopeWrapper beanScopeWrapper;
    private List<BukkitListener> listeners;
    private final Log log;

    @Inject
    public ListenerRegistrar(@NotNull BeanScopeWrapper beanScopeWrapper, @NotNull MessageSink messages) {
        this(Collections.emptyList(), messages);
        this.beanScopeWrapper = beanScopeWrapper;
    }

    /** The list itself, so the registration mechanics can be exercised without a container. */
    public ListenerRegistrar(@NotNull List<BukkitListener> listeners, @NotNull MessageSink messages) {
        this.listeners = List.copyOf(listeners);
        this.log = new Log(getClass(), messages);;
    }

    /**
     * Registers every listener that is available right now. A listener whose optional plugin is not
     * installed is skipped and reported at INFO: handing it to Bukkit would make the plugin loader
     * log a SEVERE "Failed to register events" for a dependency the server never had.
     *
     * @return the listeners that were registered, in the order they were registered
     */
    public @NotNull List<BukkitListener> registerAll(@NotNull PluginManager manager, @NotNull Plugin plugin) {
        List<BukkitListener> registered = new ArrayList<>(listeners().size());
        for (BukkitListener listener : listeners()) {
            String unavailable = listener.unavailableReason();
            if (unavailable != null) {
                String logMsg = "Skipping " + listener.getClass().getSimpleName() + ": " + unavailable;
                plugin.getLogger().info(logMsg);
                log.debug(logMsg);
                continue;
            }
            log.debug("Registered " + listener.getClass().getSimpleName());
            listener.registerEvent(manager, plugin);
            registered.add(listener);
        }
        return registered;
    }

    /** Every listener this plugin installs; exposed so a test can assert against it. */
    public @NotNull List<BukkitListener> listeners() {
        if (listeners.isEmpty()) {
            this.listeners = beanScopeWrapper.getAll(BukkitListener.class);
        }
        return listeners;
    }

}
