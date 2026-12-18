package dev.sha256.homeModule;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HomeTeleporter implements Listener {

    private final HomeModule module;
    private final HomeSettings settings;
    private final Map<UUID, Pending> pending = new HashMap<>();

    public HomeTeleporter(HomeModule module, HomeSettings settings) {
        this.module = module;
        this.settings = settings;
    }

    public void teleport(Player player, Home home) {
        cancel(player);
        if (home.location() == null) {
            settings.send(player, "world-missing", "home", home.name());
            return;
        }

        int delay = settings.getDelay();
        if (delay == 0 || player.hasPermission("homes.delay.bypass")) {
            arrive(player, home);
            return;
        }

        settings.send(player, "teleporting", "home", home.name(), "seconds", delay);
        BukkitTask task = module.later(() -> {
            pending.remove(player.getUniqueId());
            arrive(player, home);
        }, delay * 20L);
        pending.put(player.getUniqueId(), new Pending(player.getLocation().getBlock(), task));
    }

    private void arrive(Player player, Home home) {
        Location location = home.location();
        if (location == null) {
            settings.send(player, "world-missing", "home", home.name());
            return;
        }
        if (!player.teleport(location)) {
            settings.send(player, "teleport-failed", "home", home.name());
            return;
        }
        if (!settings.getSound().isEmpty()) {
            player.playSound(location, settings.getSound(), 1f, 1f);
        }
        settings.send(player, "teleported", "home", home.name());
    }

    private boolean cancel(Player player) {
        Pending wait = pending.remove(player.getUniqueId());
        if (wait == null) {
            return false;
        }
        wait.task().cancel();
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Pending wait = pending.get(event.getPlayer().getUniqueId());
        if (wait == null || !settings.isCancelOnMove() || event.getTo() == null
                || event.getTo().getBlock().equals(wait.start())) {
            return;
        }
        cancel(event.getPlayer());
        settings.send(event.getPlayer(), "cancelled-move");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (settings.isCancelOnDamage() && event.getEntity() instanceof Player player && cancel(player)) {
            settings.send(player, "cancelled-damage");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancel(event.getPlayer());
    }

    private record Pending(Block start, BukkitTask task) {
    }
}
