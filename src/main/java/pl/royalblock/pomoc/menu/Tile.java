package pl.royalblock.pomoc.menu;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.permissions.Permissible;

public class Tile {

    String id;
    List<Integer> slots = new ArrayList<>();
    Material material = Material.PAPER;
    int amount = 1;
    String head;
    String name;
    List<String> lore = List.of();
    boolean glow;
    String permission;
    List<String> actions = List.of();

    boolean visibleFor(Permissible who) {
        return permission == null || who.hasPermission(permission);
    }
}
