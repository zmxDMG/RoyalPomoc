package pl.royalblock.pomoc.menu;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.permissions.Permissible;

public record Menu(String id, String title, int rows, Material filler, String permission, List<Tile> tiles) {

    public boolean canOpen(Permissible who) {
        return permission == null || who.hasPermission(permission);
    }
}
