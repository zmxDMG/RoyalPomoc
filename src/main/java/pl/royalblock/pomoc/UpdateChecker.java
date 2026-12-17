package pl.royalblock.pomoc;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class UpdateChecker implements Listener {

    private static final String API = "https://api.github.com/repos/zmxDMG/RoyalPomoc/releases/latest";
    private static final String DOWNLOAD = "https://github.com/zmxDMG/RoyalPomoc/releases/latest";

    private final RoyalPomoc plugin;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private volatile String latest;

    public UpdateChecker(RoyalPomoc plugin) {
        this.plugin = plugin;
    }

    public void start() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, this::check);
    }

    private void check() {
        HttpRequest request = HttpRequest.newBuilder(URI.create(API))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "RoyalPomoc-UpdateChecker")
                .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return;
            }
            String tag = JsonParser.parseString(response.body()).getAsJsonObject().get("tag_name").getAsString();
            String version = tag.startsWith("v") ? tag.substring(1) : tag;
            String current = plugin.getPluginMeta().getVersion();
            if (isNewer(version, current)) {
                latest = version;
                plugin.getLogger().warning("New version available: " + version + " (you have " + current + "). Download: " + DOWNLOAD);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException e) {
            // brak neta / limit api, trudno
            plugin.getLogger().fine("Update check failed: " + e.getMessage());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        String version = latest;
        Player player = event.getPlayer();
        if (version == null || !player.hasPermission("pomoc.update")) {
            return;
        }
        String current = plugin.getPluginMeta().getVersion();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                player.sendMessage(notice(version, current));
            }
        }, 40L);
    }

    private static Component notice(String version, String current) {
        return MiniMessage.miniMessage().deserialize(
                "<gradient:#818cf8:#e879f9>RoyalPomoc</gradient> <white>new version <green><new></green> is available "
                        + "<gray>(you have <old>)</gray> <click:open_url:'" + DOWNLOAD + "'><aqua><u>Download</u></aqua></click>",
                Placeholder.unparsed("new", version), Placeholder.unparsed("old", current));
    }

    // 1.2.0 > 1.1.9
    static boolean isNewer(String remote, String local) {
        String[] a = remote.split("[.-]");
        String[] b = local.split("[.-]");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? number(a[i]) : 0;
            int y = i < b.length ? number(b[i]) : 0;
            if (x != y) {
                return x > y;
            }
        }
        return false;
    }

    private static int number(String part) {
        try {
            return Integer.parseInt(part);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
