package pl.royalblock.pomoc.menu;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {

    private final Menu menu;
    private final String previous;
    private final Map<Integer, Tile> bySlot = new HashMap<>();
    private Inventory inventory;
    private long lastClick;

    MenuHolder(Menu menu, String previous) {
        this.menu = menu;
        this.previous = previous;
    }

    void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    void put(int slot, Tile tile) {
        bySlot.put(slot, tile);
    }

    public Tile tileAt(int slot) {
        return bySlot.get(slot);
    }

    public Menu menu() {
        return menu;
    }

    public String previous() {
        return previous;
    }

    // antyspam
    boolean tooFast(long now, long gap) {
        if (now - lastClick < gap) {
            return true;
        }
        lastClick = now;
        return false;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
