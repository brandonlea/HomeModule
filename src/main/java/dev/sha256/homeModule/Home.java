package dev.sha256.homeModule;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

public record Home(String name, String world, double x, double y, double z, float yaw, float pitch, ItemStack icon) {

    public static Home at(String name, Location location, ItemStack icon) {
        return new Home(name, location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch(), icon);
    }

    public Location location() {
        World loaded = Bukkit.getWorld(world);
        return loaded == null ? null : new Location(loaded, x, y, z, yaw, pitch);
    }

    public Home withIcon(ItemStack icon) {
        return new Home(name, world, x, y, z, yaw, pitch, icon);
    }

    public Home movedTo(Location location) {
        return at(name, location, icon);
    }
}
