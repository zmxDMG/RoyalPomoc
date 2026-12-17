package pl.royalblock.pomoc.menu;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

final class Items {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private Items() {
    }

    static Component text(String raw, Player player) {
        Component c = MM.deserialize(raw, Placeholder.unparsed("player", player.getName()));
        // bez kursywy
        return c.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    static ItemStack filler(Material material) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.setHideTooltip(true));
        return item;
    }

    static ItemStack build(Tile tile, Player player) {
        ItemStack item = new ItemStack(tile.material, tile.amount);
        item.editMeta(meta -> {
            if (tile.name != null) {
                meta.customName(text(tile.name, player));
            }
            if (!tile.lore.isEmpty()) {
                List<Component> lore = new ArrayList<>();
                for (String line : tile.lore) {
                    lore.add(text(line, player));
                }
                meta.lore(lore);
            }
            if (tile.glow) {
                meta.setEnchantmentGlintOverride(true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            if (tile.head != null && meta instanceof SkullMeta skull) {
                skull.setPlayerProfile(profile(tile.head, player));
            }
        });
        return item;
    }

    private static PlayerProfile profile(String head, Player player) {
        if (head.equalsIgnoreCase("%player%")) {
            return player.getPlayerProfile();
        }
        // nick albo base64
        if (head.length() <= 16) {
            return Bukkit.createProfile(head);
        }
        UUID id = UUID.nameUUIDFromBytes(head.getBytes(StandardCharsets.UTF_8));
        PlayerProfile profile = Bukkit.createProfile(id, null);
        profile.setProperty(new ProfileProperty("textures", head));
        return profile;
    }
}
