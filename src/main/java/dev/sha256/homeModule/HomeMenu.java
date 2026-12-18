package dev.sha256.homeModule;

import dev.sha256.shaCore.menu.ConfirmMenu;
import dev.sha256.shaCore.menu.PaginatedMenu;
import dev.sha256.shaCore.util.ItemBuilder;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class HomeMenu extends PaginatedMenu<Home> {

    private final HomeModule module;
    private final HomeSettings settings;

    public HomeMenu(HomeModule module, Player player) {
        super(Placeholders.apply(player, module.getSettings().text("menu.title")),
                module.getSettings().getMenuRows(), player);
        this.module = module;
        this.settings = module.getSettings();
    }

    @Override
    protected List<Home> getEntries() {
        return module.homes(getPlayer()).getAll();
    }

    @Override
    protected ItemStack createItem(Home home) {
        Object[] values = {
                "home", home.name(),
                "world", home.world(),
                "x", (int) Math.floor(home.x()),
                "y", (int) Math.floor(home.y()),
                "z", (int) Math.floor(home.z())
        };
        ItemStack icon = home.icon() != null ? home.icon() : new ItemStack(settings.getDefaultIcon());
        return new ItemBuilder(icon)
                .name(settings.text("menu.name", values))
                .lore(settings.lines("menu.lore", values))
                .flags(ItemFlag.values())
                .build();
    }

    @Override
    protected void setControls() {
        Object[] values = {
                "count", module.homes(getPlayer()).count(),
                "limit", settings.formatLimit(module.limit(getPlayer()))
        };
        getInventory().setItem(getSize() - 5, new ItemBuilder(Material.BOOK)
                .name(settings.text("menu.info-name", values))
                .lore(settings.lines("menu.info-lore", values))
                .build());
    }

    @Override
    protected void onEntryClick(Home home, InventoryClickEvent event) {
        Player player = getPlayer();
        if (event.getClick() == ClickType.LEFT) {
            module.later(() -> {
                player.closeInventory();
                module.getTeleporter().teleport(player, home);
            }, 1L);
        } else if (event.getClick() == ClickType.SHIFT_RIGHT) {
            module.later(() -> confirmDelete(player, home), 1L);
        }
    }

    private void confirmDelete(Player player, Home home) {
        new ConfirmMenu(module.getPlugin(), settings.text("menu.delete-title", "home", home.name()), player)
                .info(createItem(home))
                .onConfirm(() -> {
                    if (module.homes(player).remove(home.name())) {
                        settings.send(player, "home-deleted", "home", home.name());
                    }
                    if (module.homes(player).count() > 0) {
                        module.openMenu(player);
                    }
                })
                .onCancel(() -> {
                    if (player.isOnline()) {
                        module.openMenu(player);
                    }
                })
                .open();
    }
}
