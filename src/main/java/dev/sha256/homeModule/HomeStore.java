package dev.sha256.homeModule;

import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class HomeStore {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    private final ConfigurationSection data;

    public HomeStore(ConfigurationSection data) {
        this.data = data;
    }

    public static boolean isValidName(String name) {
        return VALID_NAME.matcher(name).matches();
    }

    public List<Home> getAll() {
        ConfigurationSection section = data.getConfigurationSection("homes");
        if (section == null) {
            return List.of();
        }
        List<Home> homes = new ArrayList<>();
        for (String key : section.getKeys(false)) {
            Home home = read(section.getConfigurationSection(key), key);
            if (home != null) {
                homes.add(home);
            }
        }
        homes.sort(Comparator.comparing(Home::name, String.CASE_INSENSITIVE_ORDER));
        return homes;
    }

    public Home get(String name) {
        return isValidName(name) ? read(data.getConfigurationSection(path(name)), name) : null;
    }

    public int count() {
        return getAll().size();
    }

    public void put(Home home) {
        ConfigurationSection s = data.createSection(path(home.name()));
        s.set("name", home.name());
        s.set("world", home.world());
        s.set("x", home.x());
        s.set("y", home.y());
        s.set("z", home.z());
        s.set("yaw", home.yaw());
        s.set("pitch", home.pitch());
        s.set("icon", home.icon());
    }

    public boolean remove(String name) {
        if (get(name) == null) {
            return false;
        }
        data.set(path(name), null);
        return true;
    }

    private static Home read(ConfigurationSection s, String key) {
        if (s == null || !s.isString("world")) {
            return null;
        }
        return new Home(s.getString("name", key), s.getString("world"),
                s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                (float) s.getDouble("yaw"), (float) s.getDouble("pitch"), s.getItemStack("icon"));
    }

    private static String path(String name) {
        return "homes." + name.toLowerCase(Locale.ROOT);
    }
}
