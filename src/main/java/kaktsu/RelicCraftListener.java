package kaktsu;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class RelicCraftListener implements Listener {

    private final Plugin plugin;

    public RelicCraftListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCraftRelic(CraftItemEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack result = event.getRecipe().getResult();
        if (result == null) return;
        if (!result.hasItemMeta()) return;

        ItemMeta meta = result.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        // Check if item is one of our relics
        for (String relicId : RelicRegistry.ALL_RELIC_IDS) {

            NamespacedKey key = new NamespacedKey(plugin, relicId);

            if (pdc.has(key, PersistentDataType.BYTE)) {

                // Already crafted?
                if (RelicTracker.isCrafted(relicId)) {
                    player.sendMessage("§cThat relic has already been forged by another.");
                    event.setCancelled(true);
                    return;
                }

                // Mark crafted & announce
                RelicTracker.markCrafted(relicId, player);

                break;
            }
        }
    }
}
