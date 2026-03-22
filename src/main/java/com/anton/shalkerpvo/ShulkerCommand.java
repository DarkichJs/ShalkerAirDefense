package com.anton.shalkerpvo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;

import java.util.ArrayList;
import java.util.List;

public class ShulkerCommand implements CommandExecutor, TabCompleter {

    private final ShalkerPVO plugin;

    public ShulkerCommand(ShalkerPVO plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /shalkerpvo <spawn|list|kill>", NamedTextColor.YELLOW));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "spawn" -> handleSpawn(sender);
            case "list" -> handleList(sender);
            case "kill" -> handleKill(sender, args);
            default -> sender.sendMessage(Component.text("Usage: /shalkerpvo <spawn|list|kill>", NamedTextColor.YELLOW));
        }

        return true;
    }

    private void handleSpawn(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player.");
            return;
        }

        Shulker shulker = (Shulker) player.getWorld().spawnEntity(player.getLocation(), EntityType.SHULKER);
        shulker.setColor(DyeColor.RED);
        shulker.setSilent(true);
        shulker.addScoreboardTag("pvo_shulker");

        player.sendMessage(Component.text("PVO Shulker spawned!", NamedTextColor.GREEN));
    }

    private void handleList(CommandSender sender) {
        int count = 0;

        for (var world : plugin.getServer().getWorlds()) {
            for (Shulker shulker : world.getEntitiesByClass(Shulker.class)) {
                if (!shulker.getScoreboardTags().contains("pvo_shulker")) continue;

                count++;
                Location loc = shulker.getLocation();
                sender.sendMessage(Component.text(
                        "#" + count + " - " + world.getName() + " [" +
                        loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "]",
                        NamedTextColor.YELLOW));
            }
        }

        if (count == 0) {
            sender.sendMessage(Component.text("PVO Shulkers not found.", NamedTextColor.RED));
        } else {
            sender.sendMessage(Component.text("Total: " + count, NamedTextColor.GREEN));
        }
    }

    private void handleKill(CommandSender sender, String[] args) {
        List<Shulker> pvoShulkers = getPvoShulkers();

        if (pvoShulkers.isEmpty()) {
            sender.sendMessage(Component.text("PVO Shulkers not found.", NamedTextColor.RED));
            return;
        }

        // /shalkerpvo kill x y z
        if (args.length >= 4) {
            try {
                int x = Integer.parseInt(args[1]);
                int y = Integer.parseInt(args[2]);
                int z = Integer.parseInt(args[3]);

                for (Shulker shulker : pvoShulkers) {
                    Location loc = shulker.getLocation();
                    if (loc.getBlockX() == x && loc.getBlockY() == y && loc.getBlockZ() == z) {
                        shulker.remove();
                        sender.sendMessage(Component.text(
                                "PVO Shulker at [" + x + ", " + y + ", " + z + "] removed!",
                                NamedTextColor.GREEN));
                        return;
                    }
                }

                sender.sendMessage(Component.text(
                        "No PVO Shulker found at [" + x + ", " + y + ", " + z + "]",
                        NamedTextColor.RED));
            } catch (NumberFormatException e) {
                sender.sendMessage(Component.text("Usage: /shalkerpvo kill <x> <y> <z>", NamedTextColor.RED));
            }
            return;
        }

        // No coords — show list to choose from
        sender.sendMessage(Component.text("Choose a shulker to kill:", NamedTextColor.YELLOW));
        int i = 0;
        for (Shulker shulker : pvoShulkers) {
            i++;
            Location loc = shulker.getLocation();
            sender.sendMessage(Component.text(
                    "  #" + i + " - /shalkerpvo kill " +
                    loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ(),
                    NamedTextColor.GRAY));
        }
    }

    private List<Shulker> getPvoShulkers() {
        List<Shulker> result = new ArrayList<>();
        for (var world : plugin.getServer().getWorlds()) {
            for (Shulker shulker : world.getEntitiesByClass(Shulker.class)) {
                if (shulker.getScoreboardTags().contains("pvo_shulker")) {
                    result.add(shulker);
                }
            }
        }
        return result;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return List.of("spawn", "list", "kill");
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("kill")) {
            // Suggest coordinates of existing PVO shulkers
            List<String> suggestions = new ArrayList<>();
            for (Shulker shulker : getPvoShulkers()) {
                Location loc = shulker.getLocation();
                String coords = loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ();

                if (args.length == 2) {
                    suggestions.add(coords);
                } else if (args.length == 3) {
                    String prefix = args[1];
                    if (String.valueOf(loc.getBlockX()).equals(prefix)) {
                        suggestions.add(loc.getBlockY() + " " + loc.getBlockZ());
                    }
                } else if (args.length == 4) {
                    String px = args[1];
                    String py = args[2];
                    if (String.valueOf(loc.getBlockX()).equals(px) &&
                        String.valueOf(loc.getBlockY()).equals(py)) {
                        suggestions.add(String.valueOf(loc.getBlockZ()));
                    }
                }
            }
            return suggestions;
        }

        return List.of();
    }
}
