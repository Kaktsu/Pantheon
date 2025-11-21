package kaktsu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class Soulbinder implements Listener {

    // ------------------------------------------------------------
    // ITEM CREATION
    // ------------------------------------------------------------
    public static ItemStack getSoulbinder() {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        sword.setData(DataComponentTypes.ITEM_MODEL, Key.key("kaktsu", "soulbinder"));
        sword.setData(DataComponentTypes.ITEM_NAME, Component.text("Soul Binder", NamedTextColor.DARK_PURPLE));
        sword.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        return sword;
    }


    // ------------------------------------------------------------
    // PASSIVE AURA LOOP
    // ------------------------------------------------------------
    public static void startPassiveAura(Plugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(new Soulbinder(), plugin);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    ItemStack main = player.getInventory().getItemInMainHand();
                    ItemStack off = player.getInventory().getItemInOffHand();

                    boolean holding = RelicCommand.isSoulbinderItem(main) || RelicCommand.isSoulbinderItem(off);
                    if (!holding) continue;

                    World world = player.getWorld();
                    Location loc = player.getLocation().add(0, 1, 0);

                    // 💨 Soul aura
                    world.spawnParticle(Particle.SOUL, loc, 2, 0.2, 0.2, 0.2, 0);
                    world.spawnParticle(Particle.SMOKE, loc, 1, 0.1, 0.1, 0.1, 0.01);

                    // 🌑 Regeneration in darkness
                    int lightLevel = world.getBlockAt(loc).getLightLevel();
                    if (lightLevel <= 7 && player.getTicksLived() % 100 == 0) {
                        double newHealth = Math.min(player.getMaxHealth(), player.getHealth() + 1.0);
                        player.setHealth(newHealth);
                        world.playSound(loc, Sound.BLOCK_SOUL_SAND_PLACE, 0.3f, 1.8f);
                        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 5, 0.3, 0.3, 0.3, 0.01);
                    }

                    // 🧟 Undead neutrality
                    for (Entity e : world.getNearbyEntities(loc, 8, 8, 8)) {
                        if (!(e instanceof Monster mob)) continue;
                        if (!isUndead(mob)) continue;
                        try {
                            if (mob.getTarget() != null && mob.getTarget().equals(player))
                                mob.setTarget(null);
                            if (mob.getTarget() instanceof Monster target && isUndead(target))
                                mob.setTarget(null);
                        } catch (Exception ignored) {}
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // ------------------------------------------------------------
    // MAIN ABILITY — LEGION OF THE DAMNED
    // ------------------------------------------------------------
    public static void summonLegion(Player player, Plugin plugin) {
        World world = player.getWorld();
        Location loc = player.getLocation();

        // 💀 Effects
        world.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 1.5f, 0.6f);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0, 1, 0), 150, 1.5, 0.5, 1.5, 0.02);
        world.spawnParticle(Particle.ASH, loc, 100, 1.5, 0.5, 1.5, 0.02);
        player.sendMessage(Component.text("§5⚰ §7The Legion of the Damned awakens..."));

        // 🩸 Drain life
        double drain = 4.0;
        if (player.getHealth() <= drain + 0.5) {
            player.sendMessage(Component.text("§8☠ §cThe dead reject your weakness..."));
            return;
        }
        player.damage(drain);

        // 🧟 Summons
        List<LivingEntity> summons = new ArrayList<>();

        // Zombies
        for (int i = 0; i < 2; i++) {
            Zombie z = (Zombie) world.spawnEntity(
                    loc.clone().add((Math.random() - 0.5) * 3, 0, (Math.random() - 0.5) * 3),
                    EntityType.ZOMBIE
            );
            z.getEquipment().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
            setupSummon(z, player, plugin);
            summons.add(z);
        }

        // Skeletons
        for (int i = 0; i < 2; i++) {
            Skeleton s = (Skeleton) world.spawnEntity(
                    loc.clone().add((Math.random() - 0.5) * 3, 0, (Math.random() - 0.5) * 3),
                    EntityType.SKELETON
            );
            s.getEquipment().setItemInMainHand(new ItemStack(Material.BOW));
            setupSummon(s, player, plugin);
            summons.add(s);
        }

        // ⏱️ Despawn after 60s
        new BukkitRunnable() {
            @Override
            public void run() {
                for (LivingEntity e : summons) {
                    if (e.isValid()) {
                        e.getWorld().spawnParticle(Particle.SMOKE, e.getLocation(), 20, 0.5, 0.5, 0.5, 0.01);
                        e.remove();
                    }
                }
                player.sendMessage(Component.text("§7☠ §8Your undead servants fade into the void..."));
            }
        }.runTaskLater(plugin, 20L * 60);
    }

    // ------------------------------------------------------------
    // SETUP SUMMON (with skeleton AI)
    // ------------------------------------------------------------
    public static void setupSummon(LivingEntity mob, Player owner, Plugin plugin) {
        mob.setCustomName("§8Servant of " + owner.getName());
        mob.setCustomNameVisible(false);
        mob.setPersistent(false);
        mob.setRemoveWhenFarAway(true);

        // Buff stats
        if (mob.getAttribute(Attribute.MAX_HEALTH) != null)
            mob.getAttribute(Attribute.MAX_HEALTH).setBaseValue(40.0);
        mob.setHealth(40.0);
        if (mob.getAttribute(Attribute.ATTACK_DAMAGE) != null)
            mob.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(8.0);
        if (mob.getAttribute(Attribute.MOVEMENT_SPEED) != null)
            mob.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.35);

        // Equip armor
        var eq = mob.getEquipment();
        if (eq != null) {
            eq.setHelmet(new ItemStack(Material.IRON_HELMET));
            eq.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
            eq.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
            eq.setBoots(new ItemStack(Material.IRON_BOOTS));
        }

        // Equip weapons
        if (mob instanceof Zombie) {
            eq.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
        } else if (mob instanceof Skeleton) {
            eq.setItemInMainHand(new ItemStack(Material.BOW));
        }

        // Soul trail
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!mob.isValid()) { cancel(); return; }
                mob.getWorld().spawnParticle(Particle.SOUL, mob.getLocation().add(0, 1, 0), 2, 0.2, 0.2, 0.2, 0);
            }
        }.runTaskTimer(plugin, 0L, 10L);

        // Behavior loop (follow + attack)
        new BukkitRunnable() {
            long shootCooldown = 0;

            @Override
            public void run() {
                if (!mob.isValid() || !owner.isOnline()) {
                    cancel();
                    return;
                }

                double distance = mob.getLocation().distance(owner.getLocation());

                // Never attack the owner
                if (mob instanceof Monster monster && monster.getTarget() != null && monster.getTarget().equals(owner)) {
                    monster.setTarget(null);
                }

                // Stay near owner
                if (distance > 8) {
                    Vector pull = owner.getLocation().toVector().subtract(mob.getLocation().toVector()).normalize().multiply(0.4);
                    mob.setVelocity(pull);
                } else if (distance > 3 && Math.random() < 0.2) {
                    double angle = Math.random() * Math.PI * 2;
                    Vector orbit = new Vector(Math.cos(angle), 0, Math.sin(angle)).multiply(0.3);
                    mob.setVelocity(orbit);
                }

                // Attack nearest target
                LivingEntity target = getNearestTarget(owner, mob, 15);
                if (target != null && !target.equals(owner)) {
                    if (mob instanceof Zombie zombie) {
                        zombie.setTarget(target);
                    } else if (mob instanceof Skeleton skeleton) {
                        long now = System.currentTimeMillis();
                        if (now > shootCooldown) {
                            shootCooldown = now + 3000; // 3s cooldown
                            shootArrowAt(skeleton, target);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    // ------------------------------------------------------------
    // HELPERS
    // ------------------------------------------------------------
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
    private static void shootArrowAt(Skeleton skeleton, LivingEntity target) {
        World world = skeleton.getWorld();
        Location eye = skeleton.getEyeLocation();

        // Predict slight movement
        Vector targetVel = target.getVelocity().clone().multiply(0.5);
        Vector dir = target.getLocation().add(0, target.getHeight() * 0.5, 0)
                .add(targetVel)
                .toVector().subtract(eye.toVector()).normalize();

        Arrow arrow = world.spawnArrow(eye, dir, 2.2f, 8f);
        arrow.setShooter(skeleton);
        world.playSound(eye, Sound.ENTITY_SKELETON_SHOOT, 0.7f, 1.4f);
    }


    private static void lookAtEntity(LivingEntity entity, Entity target) {
        Location loc = entity.getLocation();
        Location targetLoc = target.getLocation();
        double dx = targetLoc.getX() - loc.getX();
        double dz = targetLoc.getZ() - loc.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        loc.setYaw(yaw);
        entity.teleport(loc);
    }

    private static boolean isUndead(Monster mob) {
        return mob instanceof Zombie ||
                mob instanceof Skeleton ||
                mob instanceof WitherSkeleton ||
                mob instanceof Drowned ||
                mob instanceof Husk ||
                mob instanceof Stray ||
                mob instanceof Zoglin;
    }

}
