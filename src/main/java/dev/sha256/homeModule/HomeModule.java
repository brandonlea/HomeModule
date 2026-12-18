package dev.sha256.homeModule;

import dev.sha256.shaCore.module.Module;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.scheduler.BukkitTask;

public final class HomeModule extends Module {

    public static final String USE = "homes.use";

    private HomeSettings settings;
    private HomeTeleporter teleporter;

    @Override
    protected void onStart() {
        settings = registerConfig(new HomeSettings(this));
        teleporter = new HomeTeleporter(this, settings);

        if (Bukkit.getPluginManager().getPermission(USE) == null) {
            Bukkit.getPluginManager().addPermission(
                    new Permission(USE, "Set and use homes", PermissionDefault.TRUE));
        }

        registerListener(teleporter);
        HomeCommands.all(this).forEach(this::registerCommand);
        registerPlaceholder("home_count", player -> String.valueOf(homes(player).count()));
        registerPlaceholder("home_limit", player -> settings.formatLimit(limit(player)));
    }

    @Override
    protected void onStop() {
        Bukkit.getPluginManager().removePermission(USE);
    }

    public HomeStore homes(Player player) {
        return new HomeStore(getPlayerData(player));
    }

    public int limit(Player player) {
        return HomeLimits.of(player, settings.getDefaultLimit());
    }

    public void openMenu(Player player) {
        if (homes(player).count() == 0) {
            settings.send(player, "no-homes");
            return;
        }
        new HomeMenu(this, player).open();
    }

    public HomeSettings getSettings() {
        return settings;
    }

    public HomeTeleporter getTeleporter() {
        return teleporter;
    }

    public BukkitTask later(Runnable task, long delayTicks) {
        return runLater(task, delayTicks);
    }
}
