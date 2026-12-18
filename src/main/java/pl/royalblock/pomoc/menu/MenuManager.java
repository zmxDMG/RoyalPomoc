package pl.royalblock.pomoc.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pl.royalblock.pomoc.RoyalPomoc;

public class MenuManager {

    private static final String[] DEFAULT_MENUS = {"main.yml", "commands.yml", "rules.yml"};

    private final RoyalPomoc plugin;
    private final Map<String, Menu> menus = new LinkedHashMap<>();

    public MenuManager(RoyalPomoc plugin) {
        this.plugin = plugin;
    }

    public void load() {
        menus.clear();
        File folder = new File(plugin.getDataFolder(), "menus");
        if (!folder.exists()) {
            for (String name : DEFAULT_MENUS) {
                plugin.saveResource("menus/" + name, false);
            }
        }

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            plugin.getLogger().warning("Cannot read folder " + folder.getPath());
            return;
        }
        for (File file : files) {
            String id = file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT);
            Menu menu = MenuLoader.load(id, YamlConfiguration.loadConfiguration(file), plugin.getLogger());
            if (menu != null) {
                menus.put(id, menu);
            }
        }

        if (!menus.containsKey(startMenu())) {
            plugin.getLogger().warning("start-menu '" + startMenu() + "' does not exist in menus/");
        }
        plugin.getLogger().info("Loaded menus: " + menus.size());
    }

    public void open(Player player, Menu menu, String previous) {
        MenuHolder holder = new MenuHolder(menu, previous);
        Component title = Items.text(menu.title(), player);
        Inventory inv = plugin.getServer().createInventory(holder, menu.rows() * 9, title);
        holder.setInventory(inv);

        if (menu.filler() != null) {
            var glass = Items.filler(menu.filler());
            for (int i = 0; i < inv.getSize(); i++) {
                inv.setItem(i, glass);
            }
        }
        for (Tile tile : menu.tiles()) {
            if (!tile.visibleFor(player)) {
                continue;
            }
            var item = Items.build(tile, player);
            for (int slot : tile.slots) {
                if (slot >= 0 && slot < inv.getSize()) {
                    inv.setItem(slot, item);
                    holder.put(slot, tile);
                }
            }
        }
        player.openInventory(inv);
    }

    public Menu get(String id) {
        return id == null ? null : menus.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Menu> all() {
        return menus.values();
    }

    public int count() {
        return menus.size();
    }

    public String startMenu() {
        return plugin.getConfig().getString("start-menu", "main").toLowerCase(Locale.ROOT);
    }

    public Component message(String key, String... placeholders) {
        // bez drugiego argumentu, zeby stare configi braly nowe teksty z jara
        String raw = plugin.getConfig().getString("messages." + key);
        if (raw == null) {
            raw = key;
        }
        List<TagResolver> tags = new ArrayList<>();
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            tags.add(Placeholder.unparsed(placeholders[i], placeholders[i + 1]));
        }
        return MiniMessage.miniMessage().deserialize(raw, TagResolver.resolver(tags));
    }

    static Material material(String name, Material def) {
        if (name == null) {
            return def;
        }
        Material m = Material.matchMaterial(name);
        return m != null && m.isItem() ? m : null;
    }
}
