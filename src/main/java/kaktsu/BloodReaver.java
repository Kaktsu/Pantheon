package kaktsu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class BloodReaver {

    private static final Map<UUID, Long> frenzyActive = new HashMap<>();

    // 🩸 Create item
    public static ItemStack getBloodReaver(Plugin plugin) {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        sword.setData(DataComponentTypes.ITEM_MODEL, Key.key("kaktsu", "bloodreaver"));
        sword.setData(DataComponentTypes.ITEM_NAME, Component.text("Blood Reaver", NamedTextColor.DARK_RED));
        sword.setData(DataComponentTypes.MAX_STACK_SIZE, 1);

        // 🔒 Mark as unique relic
        ItemMeta meta = sword.getItemMeta();
        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "unique_relic_id"),
                PersistentDataType.BYTE,
                (byte) 1
        );
        sword.setItemMeta(meta);

        return sword;
    }

    // 🩸 Frenzy ability
    public static void triggerBloodReaver(Player player, Plugin plugin) {
        UUID id = player.getUniqueId();

        if (frenzyActive.containsKey(id) && frenzyActive.get(id) > System.currentTimeMillis()) {
            player.sendMessage(Component.text("§c🩸 The Blood Reaver is already feeding..."));
            return;
        }

        long duration = 10_000L;
        frenzyActive.put(id, System.currentTimeMillis() + duration);
        player.sendMessage(Component.text("§4⚔ §7The Blood Reaver awakens — feed it blood!"));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1.2f, 0.8f);
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 0, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0, false, false, false));

        Set<UUID> marked = new HashSet<>();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }

                player.getWorld().spawnParticle(Particle.CRIMSON_SPORE, player.getLocation().add(0, 1, 0),
                        5, 0.3, 0.5, 0.3, 0.02);

                for (Entity e : player.getNearbyEntities(4, 4, 4)) {
                    if (e instanceof LivingEntity target && !target.equals(player)) {
                        if (!marked.contains(target.getUniqueId())) {
                            target.damage(6.0, player);
                            marked.add(target.getUniqueId());

                            double heal = 3.0;
                            double newHealth = Math.min(player.getMaxHealth(), player.getHealth() + heal);
                            player.setHealth(newHealth);

                            player.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, target.getLocation().add(0, 1, 0),
                                    10, 0.3, 0.3, 0.3, 0.1);
                            player.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_HURT, 0.8f, 0.9f);
                        }
                    }
                }

                ticks += 20;
                if (ticks >= duration / 50L) {
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 0.5f);
                    player.sendMessage(Component.text("§8🩸 §7The Blood Reaver calms — its hunger sated."));
                    frenzyActive.remove(id);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
