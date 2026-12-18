package pl.royalblock.pomoc;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.royalblock.pomoc.menu.Menu;

public class PomocCommand implements BasicCommand {

    private final RoyalPomoc plugin;

    public PomocCommand(RoyalPomoc plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("pomoc.reload")) {
                sender.sendMessage(plugin.menus().message("no-permission"));
                return;
            }
            int count = plugin.reload();
            sender.sendMessage(plugin.menus().message("reloaded", "count", String.valueOf(count)));
            return;
        }

        if (args.length == 2) {
            openFor(sender, args[0], args[1]);
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.menus().message("players-only"));
            return;
        }

        String id = args.length > 0 ? args[0] : plugin.menus().startMenu();
        Menu menu = plugin.menus().get(id);
        if (menu == null) {
            player.sendMessage(plugin.menus().message("unknown-menu", "menu", id));
            return;
        }
        if (!menu.canOpen(player)) {
            player.sendMessage(plugin.menus().message("no-permission"));
            return;
        }
        plugin.menus().open(player, menu, null);
    }

    // konsola / npc
    private void openFor(CommandSender sender, String id, String name) {
        if (!sender.hasPermission("pomoc.others")) {
            sender.sendMessage(plugin.menus().message("no-permission"));
            return;
        }
        Player target = plugin.getServer().getPlayerExact(name);
        if (target == null) {
            sender.sendMessage(plugin.menus().message("player-offline", "player", name));
            return;
        }
        Menu menu = plugin.menus().get(id);
        if (menu == null) {
            sender.sendMessage(plugin.menus().message("unknown-menu", "menu", id));
            return;
        }
        if (!menu.canOpen(target)) {
            sender.sendMessage(plugin.menus().message("no-permission"));
            return;
        }
        plugin.menus().open(target, menu, null);
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length == 2) {
            if (!source.getSender().hasPermission("pomoc.others")) {
                return List.of();
            }
            String name = args[1].toLowerCase();
            List<String> players = new ArrayList<>();
            for (Player p : plugin.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(name)) {
                    players.add(p.getName());
                }
            }
            return players;
        }
        if (args.length > 2) {
            return List.of();
        }
        String start = args.length == 0 ? "" : args[0].toLowerCase();
        List<String> list = new ArrayList<>();
        for (Menu menu : plugin.menus().all()) {
            if (menu.id().startsWith(start) && menu.canOpen(source.getSender())) {
                list.add(menu.id());
            }
        }
        if ("reload".startsWith(start) && source.getSender().hasPermission("pomoc.reload")) {
            list.add("reload");
        }
        return list;
    }

    @Override
    public String permission() {
        return "pomoc.use";
    }
}
