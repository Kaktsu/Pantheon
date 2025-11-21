package kaktsu;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class EclipseMantle implements Listener {

    public static ItemStack getEclipseMantle(Plugin plugin) {
        return createEclipseMantle(plugin);
    }


    public static ItemStack createEclipseMantle(Plugin plugin) {
        ItemStack mantle = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ArmorMeta meta = (ArmorMeta) mantle.getItemMeta();

        meta.displayName(Component.text("§5Eclipse Mantle"));
        meta.setUnbreakable(true);

        // Add an amethyst trim with the Silence pattern
        meta.setTrim(new ArmorTrim(TrimMaterial.AMETHYST, TrimPattern.SILENCE));

        // Add enchantments for flair
        meta.addEnchant(Enchantment.PROTECTION, 4, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);

        // Mark it as a relic
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "eclipse_mantle"),
                PersistentDataType.BYTE, (byte) 1);

        mantle.setItemMeta(meta);
        return mantle;
    }


    // -----------------------------------------------
    // 🌑 ECLIPSE STEP ABILITY
    // -----------------------------------------------
    public static void triggerEclipseStep(Player player, Plugin plugin) {
        Location start = player.getLocation();

        player.sendMessage("§8☽ §7You merge with the shadows...");
        player.getWorld().playSound(start, Sound.BLOCK_PORTAL_TRAVEL, 0.7f, 0.5f);
        player.getWorld().spawnParticle(Particle.REVERSE_PORTAL, start, 80, 1, 1, 1, 0.05);

        // Find nearest target
        LivingEntity target = getNearestEnemy(player, 10);
        if (target == null) {
            player.sendMessage("§7No enemies nearby for Eclipse Step.");
            return;
        }

        // Save current position
        Location origin = player.getLocation();

        // Teleport behind target
        Vector dir = target.getLocation().getDirection().normalize();
        Location strikePos = target.getLocation().subtract(dir.multiply(1.5));
        player.teleport(strikePos);
        player.getWorld().playSound(strikePos, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.6f);
        player.getWorld().spawnParticle(Particle.SMOKE, strikePos, 40, 0.5, 0.5, 0.5, 0.05);

        // Wait 3 seconds before echo strike and recall
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) return;

                // Void damage strike
                double damage = 16.0; // 8 hearts
                target.damage(damage, player);

                World world = player.getWorld();
                world.playSound(target.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1f, 0.7f);
                world.spawnParticle(Particle.SONIC_BOOM, target.getLocation().add(0, 1, 0), 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SMOKE, target.getLocation(), 50, 0.5, 0.5, 0.5, 0.05);

                // Teleport back
                if (player.isOnline() && !player.isDead()) {
                    player.teleport(origin);
                    world.playSound(origin, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
                    world.spawnParticle(Particle.REVERSE_PORTAL, origin, 50, 1, 1, 1, 0.05);
                    player.sendMessage("§8☽ §7You emerge where the shadow began...");
                }
            }
        }.runTaskLater(plugin, 60L); // 3 seconds delay (60 ticks)
    }

    private static LivingEntity getNearestEnemy(Player player, double radius) {
        LivingEntity nearest = null;
        double bestDist = radius;
        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (e instanceof LivingEntity le && !le.equals(player) && !(le instanceof ArmorStand)) {
                double dist = le.getLocation().distance(player.getLocation());
                if (dist < bestDist) {
                    bestDist = dist;
                    nearest = le;
                }
            }
        }
        return nearest;
    }
}
