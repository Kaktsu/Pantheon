package kaktsu;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SummonHandler {

    public static void setupSummon(LivingEntity mob, Player owner, Plugin plugin) {
        mob.setCustomName("§8Servant of " + owner.getName());
        mob.setCustomNameVisible(false);
        mob.setPersistent(false);
        mob.setRemoveWhenFarAway(true);

        // Buff stats
        mob.getAttribute(Attribute.MAX_HEALTH).setBaseValue(40.0);
        mob.setHealth(40.0);
        mob.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(8.0);
        mob.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.35);

        // Armor loadout
        if (mob instanceof Zombie || mob instanceof Skeleton) {
            var eq = mob.getEquipment();
            if (eq != null) {
                eq.setHelmet(new ItemStack(Material.IRON_HELMET));
                eq.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
                eq.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
                eq.setBoots(new ItemStack(Material.IRON_BOOTS));
            }
        }

        // Particle trail
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!mob.isValid()) { cancel(); return; }
                mob.getWorld().spawnParticle(Particle.SOUL, mob.getLocation().add(0, 1, 0), 2, 0.2, 0.2, 0.2, 0);
            }
        }.runTaskTimer(plugin, 0L, 10L);

        // Behavior loop
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!mob.isValid() || !owner.isOnline()) { cancel(); return; }

                double distance = mob.getLocation().distance(owner.getLocation());
                World world = mob.getWorld();

                // Never attack owner
                if (mob instanceof Monster monster && monster.getTarget() != null && monster.getTarget().equals(owner))
                    monster.setTarget(null);

                // Stay near owner
                if (distance > 8) {
                    Vector pull = owner.getLocation().toVector().subtract(mob.getLocation().toVector()).normalize().multiply(0.4);
                    mob.setVelocity(pull);
                } else if (distance > 3 && Math.random() < 0.2) {
                    double angle = Math.random() * Math.PI * 2;
                    Vector orbit = new Vector(Math.cos(angle), 0, Math.sin(angle)).multiply(0.3);
                    mob.setVelocity(orbit);
                }

                // Attack nearby targets
                LivingEntity nearest = getNearestTarget(owner, mob, 15);
                if (nearest != null && !nearest.equals(owner)) {
                    if (mob instanceof Monster monster) {
                        monster.setTarget(nearest);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // Helper: Find nearest target
    private static LivingEntity getNearestTarget(Player owner, LivingEntity mob, double radius) {
        LivingEntity nearest = null;
        double closestDistance = radius;

        for (Entity e : mob.getNearbyEntities(radius, radius, radius)) {
            if (e instanceof LivingEntity le && !le.equals(owner)) {
                if (le.getCustomName() != null && le.getCustomName().contains("Servant of")) continue;
                double distance = le.getLocation().distance(mob.getLocation());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    nearest = le;
                }
            }
        }

        return nearest;
    }
}
