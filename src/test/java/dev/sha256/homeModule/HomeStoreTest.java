package dev.sha256.homeModule;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomeStoreTest {

    private final YamlConfiguration yaml = new YamlConfiguration();
    private final HomeStore homes = new HomeStore(yaml.createSection("modules.Homes"));

    @Test
    void startsEmpty() {
        assertEquals(0, homes.count());
        assertNull(homes.get("base"));
    }

    @Test
    void survivesSavingAndLoading() throws Exception {
        Home base = new Home("Base", "world", 10.5, 64, -20.25, 90f, -12.5f, null);
        homes.put(base);

        YamlConfiguration loaded = new YamlConfiguration();
        loaded.loadFromString(yaml.saveToString());
        HomeStore reloaded = new HomeStore(loaded.getConfigurationSection("modules.Homes"));

        assertEquals(base, reloaded.get("Base"));
    }

    @Test
    void namesIgnoreCase() {
        homes.put(home("Base"));
        homes.put(home("BASE"));

        assertEquals(1, homes.count());
        assertEquals("BASE", homes.get("base").name());
    }

    @Test
    void sortsByName() {
        homes.put(home("mine"));
        homes.put(home("Base"));
        homes.put(home("farm"));

        assertEquals(List.of("Base", "farm", "mine"), homes.getAll().stream().map(Home::name).toList());
    }

    @Test
    void removesHomes() {
        homes.put(home("base"));

        assertTrue(homes.remove("BASE"));
        assertFalse(homes.remove("base"));
        assertEquals(0, homes.count());
    }

    @Test
    void rejectsNamesThatWouldBreakTheFile() {
        assertTrue(HomeStore.isValidName("my-base_2"));
        assertFalse(HomeStore.isValidName("my.base"));
        assertFalse(HomeStore.isValidName(""));
        assertFalse(HomeStore.isValidName("a".repeat(33)));
        assertNull(homes.get("my.base"));
    }

    private static Home home(String name) {
        return new Home(name, "world", 0, 64, 0, 0f, 0f, null);
    }
}
