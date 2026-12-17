package pl.royalblock.pomoc.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

final class MenuLoader {

    private MenuLoader() {
    }

    static Menu load(String id, YamlConfiguration yml, Logger log) {
        int rows = Math.clamp(yml.getInt("rows", 3), 1, 6);

        Material filler = null;
        String fillerName = yml.getString("filler");
        if (fillerName != null && !fillerName.equalsIgnoreCase("none")) {
            filler = MenuManager.material(fillerName, null);
            if (filler == null) {
                log.warning(id + ".yml: unknown filler " + fillerName);
            }
        }

        List<Tile> tiles = new ArrayList<>();
        ConfigurationSection section = yml.getConfigurationSection("items");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection t = section.getConfigurationSection(key);
                if (t != null) {
                    tiles.add(tile(id, key, t, log));
                }
            }
        }

        return new Menu(id, yml.getString("title", id), rows, filler, yml.getString("permission"), tiles);
    }

    private static Tile tile(String menu, String key, ConfigurationSection t, Logger log) {
        Tile tile = new Tile();
        tile.id = key;
        if (t.isList("slot")) {
            tile.slots = t.getIntegerList("slot");
        } else {
            tile.slots.add(t.getInt("slot", -1));
        }

        tile.head = t.getString("head");
        if (tile.head != null) {
            tile.material = Material.PLAYER_HEAD;
        } else if (t.contains("material")) {
            Material m = MenuManager.material(t.getString("material"), null);
            if (m != null) {
                tile.material = m;
            } else {
                log.warning(menu + ".yml: bad material in " + key);
            }
        }
        tile.amount = Math.clamp(t.getInt("amount", 1), 1, tile.material.getMaxStackSize());
        tile.name = t.getString("name");
        tile.lore = t.getStringList("lore");
        tile.glow = t.getBoolean("glow");
        tile.permission = t.getString("permission");
        tile.actions = t.getStringList("actions");
        return tile;
    }
}
