package kaktsu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;
import java.util.*;

public class RelicCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public RelicCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        World world = player.getWorld();

        if (args.length == 0 || !args[0].equalsIgnoreCase("use")) {
            player.sendMessage(Component.text("§eUsage: /relic use"));
            return true;
        }

        // 🔥 Ember Crown ability
        if (isWearingEmberCrown(player)) {
            if (onCooldown(player, 25_000)) return true;
            triggerFirebladeDescent(player);
            return true;
        }

        // 💀 Soulbinder ability
        if (isHoldingSoulbinder(player)) {
            if (onCooldown(player, 120_000)) return true;
            triggerSoulbinderLegion(player);
            return true;
        }

        if (isWearingEclipseMantle(player)) {
            if (onCooldown(player, 45_000)) return true;
            EclipseMantle.triggerEclipseStep(player, plugin);
            return true;
        }


        if (isHoldingBloodReaver(player)) {
            if (onCooldown(player, 45_000)) return true;
            BloodReaver.triggerBloodReaver(player, plugin);
            return true;
        }

        if (AvarisPrime.isAvarisPrime(player.getInventory().getItemInMainHand(), plugin)) {
            if (onCooldown(player, 30_000)) return true;
            AvarisPrime.triggerAvarisPrime(player, plugin);
            return true;
        }





        // ❌ No relic equipped
        player.sendMessage(Component.text("§cYou are not holding or wearing a valid relic!"));
        world.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 0.6f);
        return true;
    }

    // ------------------------------------------------------------
    // COOLDOWN HANDLER
    // ------------------------------------------------------------
    private boolean onCooldown(Player player, long cooldownTime) {
        long now = System.currentTimeMillis();
        long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < cooldownTime) {
            long remain = (cooldownTime - (now - last)) / 1000L;
            player.sendMessage(Component.text("§cYour relic is recharging! (" + remain + "s)"));
            return true;
        }
        cooldowns.put(player.getUniqueId(), now);
        return false;
    }

    // ------------------------------------------------------------
    // EMBER CROWN CHECK
    // ------------------------------------------------------------
    private boolean isWearingEmberCrown(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || !helmet.hasItemMeta()) return false;
        var meta = helmet.getItemMeta();

        if (meta.displayName() != null) {
            String name = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                    .serialize(meta.displayName());
            if (name.equalsIgnoreCase("Ember Crown")) return true;
        }

        try {
            Key model = helmet.getData(DataComponentTypes.ITEM_MODEL);
            return model != null && model.equals(Key.key("kaktsu:crown"));
        } catch (NoSuchMethodError ignored) {
        }

        return false;
    }

    // ------------------------------------------------------------
    // SOULBINDER CHECK
    // ------------------------------------------------------------
    public static boolean isSoulbinderItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        var meta = item.getItemMeta();

        if (meta.displayName() != null) {
            String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                    .serialize(meta.displayName());
            if (plain.toLowerCase().contains("soul binder")) return true;
        }

        try {
            var model = item.getData(DataComponentTypes.ITEM_MODEL);
            return model != null && model.equals(Key.key("kaktsu:soulbinder"));
        } catch (NoSuchMethodError ignored) {
        }

        return false;
    }

    private boolean isHoldingSoulbinder(Player player) {
        return isSoulbinderItem(player.getInventory().getItemInMainHand())
                || isSoulbinderItem(player.getInventory().getItemInOffHand());
    }

    // ------------------------------------------------------------
    // ECLIPSEMANTLE     CHECK
    // ------------------------------------------------------------


    private boolean isWearingEclipseMantle(Player player) {
        ItemStack chest = player.getInventory().getChestplate();
        if (chest == null || !chest.hasItemMeta()) return false;
        return chest.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "eclipse_mantle"));
    }

    // ------------------------------------------------------------
    // BLOODREAVER     CHECK
    // ------------------------------------------------------------


    private boolean isHoldingBloodReaver(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !item.hasItemMeta()) return false;
        try {
            Key model = item.getData(DataComponentTypes.ITEM_MODEL);
            return model != null && model.equals(Key.key("kaktsu:bloodreaver"));
        } catch (NoSuchMethodError ignored) { }
        return false;
    }

    // ------------------------------------------------------------
    // AVARISPRIME     CHECK
    // ------------------------------------------------------------

    private boolean isHoldingAvarisPrime(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !item.hasItemMeta()) return false;
        try {
            Key model = item.getData(DataComponentTypes.ITEM_MODEL);
            return model != null && model.equals(Key.key("kaktsu:avaris"));
        } catch (NoSuchMethodError ignored) { }
        return false;
    }



    // ------------------------------------------------------------
    // EMBER CROWN ABILITY
    // ------------------------------------------------------------
    private void triggerFirebladeDescent(Player player) {
        World world = player.getWorld();
        Location groundLoc = player.getLocation();
        Location start = groundLoc.clone().add(0, 25, 0);

        world.playSound(groundLoc, Sound.ITEM_TRIDENT_THUNDER, 1f, 0.6f);
        world.spawnParticle(Particle.FLAME, groundLoc, 100, 1, 1, 1, 0.02);

        ArmorStand sword = (ArmorStand) world.spawnEntity(start, EntityType.ARMOR_STAND);
        sword.setInvisible(true);
        sword.setGravity(false);
        sword.setSmall(true);
        sword.setMarker(true);
        sword.setCollidable(false);
        sword.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
        sword.setRightArmPose(new EulerAngle(Math.toRadians(270), 0, 0));

        Vector velocity = new Vector(0, -0.9, 0); // fast downward movement
        long spawnTime = System.currentTimeMillis();
        Set<UUID> hitEntities = new HashSet<>();

        new BukkitRunnable() {
            boolean exploded = false;

            @Override
            public void run() {
                if (!sword.isValid()) {
                    cancel();
                    return;
                }

                // failsafe - remove after 5 seconds
                if (System.currentTimeMillis() - spawnTime > 5000) {
                    sword.remove();
                    cancel();
                    return;
                }

                Location current = sword.getLocation();
                Location next = current.clone().add(velocity);
                sword.teleport(next);

                world.spawnParticle(Particle.FLAME, next.clone().add(0, 0.3, 0), 25, 0.2, 0.3, 0.2, 0.02);

                // ☄️ Damage entities it passes through
                for (Entity e : world.getNearbyEntities(next, 1.5, 1.5, 1.5)) {
                    if (e instanceof LivingEntity target && !target.equals(player) && !(e instanceof ArmorStand)) {
                        if (hitEntities.add(target.getUniqueId())) { // hit once
                            target.setFireTicks(100);
                            target.damage(8.0, player);

                            Vector knock = target.getLocation().toVector().subtract(next.toVector()).normalize().multiply(0.6);
                            knock.setY(0.4);
                            target.setVelocity(knock);

                            world.spawnParticle(Particle.LAVA, target.getLocation().add(0, 1, 0), 8, 0.3, 0.3, 0.3, 0.02);
                            world.playSound(target.getLocation(), Sound.ENTITY_BLAZE_HURT, 0.7f, 1.8f);
                        }
                    }
                }

                // 🌋 Detect ground for explosion
                Location below = next.clone().subtract(0, 0.6, 0);
                if (!exploded && below.getBlock().getType().isSolid()) {
                    exploded = true;
                    explode(below, player);
                    sword.remove();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }


    private void explode(Location impactLoc, Player player) {
        World world = impactLoc.getWorld();
        world.playSound(impactLoc, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);
        world.spawnParticle(Particle.EXPLOSION_EMITTER, impactLoc, 1);
        world.spawnParticle(Particle.FLAME, impactLoc, 200, 3, 1, 3, 0.08);
        world.spawnParticle(Particle.SMOKE, impactLoc, 80, 3, 1, 3, 0.05);

        for (Entity e : world.getNearbyEntities(impactLoc, 7, 7, 7)) {
            if (e instanceof LivingEntity target && !target.equals(player)) {
                target.setFireTicks(100);
                double distance = target.getLocation().distance(impactLoc);
                double damage = Math.max(0, 22 - (distance * 0.9));
                target.damage(damage, player);

                Vector knock = target.getLocation().toVector()
                        .subtract(impactLoc.toVector()).normalize().multiply(1.5);
                knock.setY(0.8);
                target.setVelocity(knock);
            }
        }

        player.sendMessage(Component.text("§6⚔ §cEmber Strike unleashed from the heavens! §6⚔"));
    }

    // ------------------------------------------------------------
    // SOULBINDER ABILITY
    // ------------------------------------------------------------
    private void triggerSoulbinderLegion(Player player) {
        World world = player.getWorld();
        Location loc = player.getLocation();

        if (player.getHealth() <= 4.0) {
            player.sendMessage(Component.text("§8☠ §cThe relic refuses your weakness..."));
            world.playSound(loc, Sound.ENTITY_WITHER_AMBIENT, 1f, 0.5f);
            return;
        }

        player.damage(0.1);
        player.setHealth(Math.max(1.0, player.getHealth() - 4.0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0, false, false, false));

        world.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 1.5f, 0.6f);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.add(0, 1, 0), 150, 1.5, 0.5, 1.5, 0.02);
        player.sendMessage(Component.text("§5⚰ §7The Legion of the Damned awakens..."));

        List<LivingEntity> servants = new ArrayList<>();

        // Zombies
        for (int i = 0; i < 2; i++) {
            Zombie z = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
            z.getEquipment().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
            SummonHandler.setupSummon(z, player, plugin);
            servants.add(z);
        }

        // Skeletons
        for (int i = 0; i < 2; i++) {
            Skeleton s = (Skeleton) world.spawnEntity(loc, EntityType.SKELETON);
            s.getEquipment().setItemInMainHand(new ItemStack(Material.BOW));
            SummonHandler.setupSummon(s, player, plugin);
            servants.add(s);
        }

        // Legion behavior
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 1200) { // 60 seconds
                    for (LivingEntity e : servants) {
                        if (e.isValid()) {
                            world.spawnParticle(Particle.SOUL, e.getLocation(), 50, 0.5, 0.5, 0.5, 0.05);
                            e.remove();
                        }
                    }
                    player.sendMessage(Component.text("§8☠ §7Your Legion fades back into the abyss..."));
                    cancel();
                    return;
                }

                for (LivingEntity e : servants) {
                    if (!e.isValid()) continue;
                    world.spawnParticle(Particle.SOUL, e.getLocation().add(0, 1, 0), 2, 0.2, 0.2, 0.2, 0);

                    LivingEntity target = getNearestTarget(player, e, 12);
                    if (target != null && !target.equals(player)) {
                        if (e instanceof Mob mob && !(target instanceof Monster)) {
                            mob.setTarget(target);
                        }
                    }
                }
                ticks += 20;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private LivingEntity getNearestTarget(Player owner, LivingEntity servant, double range) {
        LivingEntity nearest = null;
        double bestDist = range;

        for (Entity e : servant.getNearbyEntities(range, range, range)) {
            if (e instanceof LivingEntity target && !target.equals(owner)) {
                if (!(target instanceof Monster)) {
                    double dist = servant.getLocation().distance(target.getLocation());
                    if (dist < bestDist) {
                        nearest = target;
                        bestDist = dist;
                    }
                }
            }
        }
        return nearest;


    }
}
