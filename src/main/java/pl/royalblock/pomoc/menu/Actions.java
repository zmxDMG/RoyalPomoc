package pl.royalblock.pomoc.menu;

import java.util.Locale;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import pl.royalblock.pomoc.RoyalPomoc;

// [menu] [back] [close] [player] [console] [message] [sound]
class Actions {

    private final RoyalPomoc plugin;

    Actions(RoyalPomoc plugin) {
        this.plugin = plugin;
    }

    void run(Player player, MenuHolder holder, Tile tile) {
        if (!player.isOnline()) {
            return;
        }
        for (String line : tile.actions) {
            String type = line;
            String arg = "";
            int end = line.indexOf(']');
            if (line.startsWith("[") && end > 0) {
                type = line.substring(1, end).toLowerCase(Locale.ROOT);
                arg = line.substring(end + 1).trim().replace("%player%", player.getName());
            }

            switch (type) {
                case "menu" -> openMenu(player, arg, holder.menu().id());
                case "back" -> {
                    if (holder.previous() != null) {
                        openMenu(player, holder.previous(), null);
                    } else {
                        player.closeInventory();
                    }
                }
                case "close" -> player.closeInventory();
                case "player" -> player.performCommand(stripSlash(arg));
                case "console" -> plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), stripSlash(arg));
                case "message" -> player.sendMessage(MiniMessage.miniMessage().deserialize(arg,
                        Placeholder.unparsed("player", player.getName())));
                case "sound" -> playSound(player, arg);
                default -> plugin.getLogger().warning("Unknown action in item " + tile.id + ": " + line);
            }
        }
    }

    private void openMenu(Player player, String id, String from) {
        Menu menu = plugin.menus().get(id);
        if (menu == null) {
            player.sendMessage(plugin.menus().message("unknown-menu", "menu", id));
            return;
        }
        if (!menu.canOpen(player)) {
            player.sendMessage(plugin.menus().message("no-permission"));
            return;
        }
        plugin.menus().open(player, menu, from);
    }

    private void playSound(Player player, String arg) {
        try {
            player.playSound(Sound.sound(Key.key(arg), Sound.Source.MASTER, 1f, 1f));
        } catch (InvalidKeyException e) {
            plugin.getLogger().warning("Invalid sound key: " + arg);
        }
    }

    private static String stripSlash(String cmd) {
        return cmd.startsWith("/") ? cmd.substring(1) : cmd;
    }
}
