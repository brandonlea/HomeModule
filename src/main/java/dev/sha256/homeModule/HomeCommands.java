package dev.sha256.homeModule;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class HomeCommands {

    private HomeCommands() {
    }

    public static List<BaseCommand> all(HomeModule module) {
        return List.of(new HomeCommand(module), new HomesCommand(module), new SetHomeCommand(module),
                new DelHomeCommand(module), new HomeIconCommand(module));
    }

    private abstract static class PlayerHomeCommand extends BaseCommand {

        final HomeModule module;

        PlayerHomeCommand(HomeModule module, String name) {
            super(name);
            this.module = module;
            permission(HomeModule.USE);
            playerOnly();
        }

        Home find(Player player, String name) {
            Home home = module.homes(player).get(name);
            if (home == null) {
                module.getSettings().send(player, "unknown-home", "home", name);
            }
            return home;
        }
    }

    private static final class HomeCommand extends PlayerHomeCommand {

        HomeCommand(HomeModule module) {
            super(module, "home");
            description("Teleport to a home");
            optionalArg("name", new HomeArgument(module));
        }

        @Override
        protected void execute(CommandContext context) {
            Player player = context.player();
            String name = context.getOrDefault("name", null);
            if (name != null) {
                Home home = find(player, name);
                if (home != null) {
                    module.getTeleporter().teleport(player, home);
                }
                return;
            }

            List<Home> homes = module.homes(player).getAll();
            if (homes.size() == 1) {
                module.getTeleporter().teleport(player, homes.get(0));
            } else {
                module.openMenu(player);
            }
        }
    }

    private static final class HomesCommand extends PlayerHomeCommand {

        HomesCommand(HomeModule module) {
            super(module, "homes");
            description("Open your homes menu");
        }

        @Override
        protected void execute(CommandContext context) {
            module.openMenu(context.player());
        }
    }

    private static final class SetHomeCommand extends PlayerHomeCommand {

        SetHomeCommand(HomeModule module) {
            super(module, "sethome");
            description("Set a home, or move one to where you stand");
            optionalArg("name", new HomeArgument(module));
        }

        @Override
        protected void execute(CommandContext context) {
            Player player = context.player();
            HomeSettings settings = module.getSettings();
            String name = context.getOrDefault("name", settings.getDefaultName());

            if (!HomeStore.isValidName(name)) {
                settings.send(player, "invalid-name");
                return;
            }
            if (settings.isDisabled(player.getWorld())) {
                settings.send(player, "world-disabled");
                return;
            }

            HomeStore homes = module.homes(player);
            Home existing = homes.get(name);
            if (existing != null) {
                homes.put(existing.movedTo(player.getLocation()));
                settings.send(player, "home-moved", "home", existing.name());
                return;
            }

            int limit = module.limit(player);
            if (homes.count() >= limit) {
                settings.send(player, "limit-reached", "limit", settings.formatLimit(limit));
                return;
            }
            homes.put(Home.at(name, player.getLocation(), null));
            settings.send(player, "home-set", "home", name,
                    "count", homes.count(), "limit", settings.formatLimit(limit));
        }
    }

    private static final class DelHomeCommand extends PlayerHomeCommand {

        DelHomeCommand(HomeModule module) {
            super(module, "delhome");
            description("Delete a home");
            arg("name", new HomeArgument(module));
        }

        @Override
        protected void execute(CommandContext context) {
            Player player = context.player();
            Home home = find(player, context.get("name"));
            if (home != null) {
                module.homes(player).remove(home.name());
                module.getSettings().send(player, "home-deleted", "home", home.name());
            }
        }
    }

    private static final class HomeIconCommand extends PlayerHomeCommand {

        HomeIconCommand(HomeModule module) {
            super(module, "sethomeicon");
            description("Use the item in your hand as a home's menu icon");
            arg("name", new HomeArgument(module));
        }

        @Override
        protected void execute(CommandContext context) {
            Player player = context.player();
            Home home = find(player, context.get("name"));
            if (home == null) {
                return;
            }
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                module.getSettings().send(player, "icon-no-item");
                return;
            }
            module.homes(player).put(home.withIcon(new ItemStack(hand.getType())));
            module.getSettings().send(player, "icon-set", "home", home.name());
        }
    }
}
