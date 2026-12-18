package dev.sha256.homeModule;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.module.Module;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class HomeSettings extends Config {

    private final Module module;
    private int defaultLimit;
    private String defaultName;
    private List<String> disabledWorlds = List.of();
    private int delay;
    private boolean cancelOnMove;
    private boolean cancelOnDamage;
    private String sound;
    private int menuRows;
    private Material defaultIcon;

    public HomeSettings(Module module) {
        super(module, "config.yml");
        this.module = module;
    }

    @Override
    protected void setDefaults() {
        try (InputStream in = module.getResource("config.yml")) {
            if (in != null) {
                getConfig().setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            getLogger().warning("Could not read the default config.yml");
        }
    }

    @Override
    protected void loadValues() {
        defaultLimit = Math.max(0, getConfig().getInt("homes.default-limit", 1));
        String name = getConfig().getString("homes.default-name", "home");
        defaultName = HomeStore.isValidName(name) ? name : "home";
        disabledWorlds = getConfig().getStringList("homes.disabled-worlds");
        delay = Math.max(0, getConfig().getInt("teleport.delay", 3));
        cancelOnMove = getConfig().getBoolean("teleport.cancel-on-move", true);
        cancelOnDamage = getConfig().getBoolean("teleport.cancel-on-damage", true);
        sound = getConfig().getString("teleport.sound", "").trim();
        menuRows = Math.max(2, Math.min(6, getConfig().getInt("menu.rows", 4)));
        Material icon = Material.matchMaterial(getConfig().getString("menu.default-icon", "RED_BED"));
        defaultIcon = icon == null || !icon.isItem() || icon.isAir() ? Material.RED_BED : icon;
    }

    public String text(String key, Object... replacements) {
        return ColorUtil.color(fill(getConfig().getString(key, key), replacements));
    }

    public List<String> lines(String key, Object... replacements) {
        return getConfig().getStringList(key).stream()
                .map(line -> ColorUtil.color(fill(line, replacements)))
                .toList();
    }

    public void send(CommandSender sender, String key, Object... replacements) {
        sender.sendMessage(text("messages.prefix") + text("messages." + key, replacements));
    }

    public String formatLimit(int limit) {
        return limit == HomeLimits.UNLIMITED ? text("menu.unlimited") : String.valueOf(limit);
    }

    public boolean isDisabled(World world) {
        return disabledWorlds.stream().anyMatch(world.getName()::equalsIgnoreCase);
    }

    private static String fill(String text, Object... replacements) {
        String result = text;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            result = result.replace("{" + replacements[i] + "}", String.valueOf(replacements[i + 1]));
        }
        return result;
    }

    public int getDefaultLimit() {
        return defaultLimit;
    }

    public String getDefaultName() {
        return defaultName;
    }

    public int getDelay() {
        return delay;
    }

    public boolean isCancelOnMove() {
        return cancelOnMove;
    }

    public boolean isCancelOnDamage() {
        return cancelOnDamage;
    }

    public String getSound() {
        return sound;
    }

    public int getMenuRows() {
        return menuRows;
    }

    public Material getDefaultIcon() {
        return defaultIcon;
    }
}
