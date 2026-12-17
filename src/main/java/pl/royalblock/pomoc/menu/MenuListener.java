package pl.royalblock.pomoc.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import pl.royalblock.pomoc.RoyalPomoc;

public class MenuListener implements Listener {

    private final RoyalPomoc plugin;
    private final Actions actions;

    public MenuListener(RoyalPomoc plugin) {
        this.plugin = plugin;
        this.actions = new Actions(plugin);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof MenuHolder holder)) {
            return;
        }
        // nic nie wyjmiesz
        event.setCancelled(true);

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Tile tile = holder.tileAt(event.getRawSlot());
        if (tile == null || tile.actions.isEmpty()) {
            return;
        }
        if (holder.tooFast(System.currentTimeMillis(), 250)) {
            return;
        }
        // tick pozniej, inaczej gui sie sypie
        plugin.getServer().getScheduler().runTask(plugin, () -> actions.run(player, holder, tile));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}
