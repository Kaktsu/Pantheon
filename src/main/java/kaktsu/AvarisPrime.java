package kaktsu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class AvarisPrime implements Listener {

    private static final String RELIC_ID = "relic_avaris_prime";

    // ------------------------------------------------------------
    // ITEM CREATION
    // ------------------------------------------------------------
    public static ItemStack getAvarisPrime(Plugin plugin) {
        ItemStack pickaxe = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = pickaxe.getItemMeta();

        meta.displayName(Component.text("Avaris Prime", NamedTextColor.GOLD));
        meta.setUnbreakable(true);

        // Custom model & relic ID
        pickaxe.setData(DataComponentTypes.ITEM_MODEL, Key.key("kaktsu", "avaris"));
        pickaxe.setData(DataComponentTypes.MAX_STACK_SIZE, 1);

        // Unique relic key
        PersistentDataContainer data = meta.getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(plugin, "relic_id");
        data.set(key, PersistentDataType.STRING, RELIC_ID);

        pickaxe.setItemMeta(meta);
        return pickaxe;
    }

    // ------------------------------------------------------------
    // VERIFY RELIC
    // ------------------------------------------------------------
    public static boolean isAvarisPrime(ItemStack item, Plugin plugin) {
        if (item == null || !item.hasItemMeta()) return false;
        PersistentDataContainer data = item.getItemMeta().getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(plugin, "relic_id");
        return RELIC_ID.equals(data.get(key, PersistentDataType.STRING));
    }

    // ------------------------------------------------------------
    // ABILITY: Greed Pulse
    // ------------------------------------------------------------
    public static void triggerAvarisPrime(Player player, Plugin plugin) {
        World world = player.getWorld();
        Location center = player.getLocation();

        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 1.2f, 1.6f);
        world.spawnParticle(Particle.END_ROD, center.add(0, 1, 0), 40, 0.6, 0.5, 0.6, 0.01);
        player.sendMessage(Component.text("§6⛏ §7Avaris Prime hums with greed..."));

        Set<Material> valuableBlocks = EnumSet.of(
                Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
                Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
                Material.ANCIENT_DEBRIS, Material.NETHER_GOLD_ORE,
                Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
                Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE
        );

        new BukkitRunnable() {
            int radius = 3;
            int maxRadius = 15;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }

                radius++;
                if (radius > maxRadius) {
                    player.sendMessage(Component.text("§e✨ §7Avaris Prime’s greed subsides."));
                    world.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 0.8f, 1.3f);
                    cancel();
                    return;
                }

                for (Block b : getNearbyBlocks(center, radius)) {
                    if (valuableBlocks.contains(b.getType())) {
                        Location loc = b.getLocation().add(0.5, 0.5, 0.5);
                        world.spawnParticle(Particle.GLOW, loc, 8, 0.2, 0.2, 0.2, 0.01);
                        world.spawnParticle(Particle.CRIT, loc, 5, 0.2, 0.2, 0.2, 0.02);
                        world.playSound(loc, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.5f, 1.6f);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private static List<Block> getNearbyBlocks(Location center, int radius) {
        List<Block> blocks = new ArrayList<>();
        World world = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.sqrt(x * x + y * y + z * z) <= radius) {
                        blocks.add(world.getBlockAt(cx + x, cy + y, cz + z));
                    }
                }
            }
        }
        return blocks;
    }
}
