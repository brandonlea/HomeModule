package dev.sha256.homeModule;

import dev.sha256.shaCore.command.argument.ArgumentType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class HomeArgument implements ArgumentType<String> {

    private final HomeModule module;

    public HomeArgument(HomeModule module) {
        this.module = module;
    }

    @Override
    public String parse(CommandSender sender, String input) {
        return input;
    }

    @Override
    public List<String> suggest(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            return List.of();
        }
        return module.homes(player).getAll().stream().map(Home::name).toList();
    }
}
