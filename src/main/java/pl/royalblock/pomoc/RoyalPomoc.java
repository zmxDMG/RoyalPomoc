package pl.royalblock.pomoc;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bstats.bukkit.Metrics;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pl.royalblock.pomoc.menu.MenuHolder;
import pl.royalblock.pomoc.menu.MenuListener;
import pl.royalblock.pomoc.menu.MenuManager;

public class RoyalPomoc extends JavaPlugin {

    private static final int BSTATS_ID = 36120;

    private MenuManager menus;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        menus = new MenuManager(this);
        menus.load();

        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        PomocCommand command = new PomocCommand(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register("pomoc", "Menu pomocy", List.of("help", "h"), command));

        if (getConfig().getBoolean("update-checker", true)) {
            new UpdateChecker(this).start();
        }
        if (getConfig().getBoolean("metrics", true)) {
            new Metrics(this, BSTATS_ID);
        }
    }

    @Override
    public void onDisable() {
        // zamknij stare menu przy reloadzie
        for (Player player : getServer().getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder(false) instanceof MenuHolder) {
                player.closeInventory();
            }
        }
    }

    public int reload() {
        reloadConfig();
        menus.load();
        return menus.count();
    }

    public MenuManager menus() {
        return menus;
    }
}
