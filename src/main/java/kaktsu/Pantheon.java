package kaktsu;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class Pantheon extends JavaPlugin {

    @Override
    public void onEnable() {


        getServer().getPluginManager().registerEvents(new RelicCraftListener(this), this);

        RelicTracker.init(this);
        // 🧭 Register custom crafting recipes
        registerRelicRecipes();

        // 🗡️ Register relic command handler
        getCommand("relic").setExecutor(new RelicCommand(this));

        // 💀 Start passive aura for Soulbinder
        Soulbinder.startPassiveAura(this);

        // 🔥 Register Ember Crown listener
        getServer().getPluginManager().registerEvents(new EmberCrown(this), this);

        // 🌑 Register Eclipse Mantle listener
        getServer().getPluginManager().registerEvents(new EclipseMantle(), this);

        // 💉 Blood Reaver & Avaris Prime — no need for constructors since they’re static utilities
        // (we’re not creating instances here anymore)
        // They are accessed statically from RelicCommand, e.g. BloodReaver.triggerBloodReaver(player, plugin)

        getLogger().info("⚔ Pantheon relics loaded successfully!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Pantheon relics disabled.");
    }


    private void registerRelicRecipes() {
        // --- Ember Crown ---
        {
            var key = new org.bukkit.NamespacedKey(this, "ember_crown");
            var recipe = new org.bukkit.inventory.ShapedRecipe(key, EmberCrown.getCrown(this));
            recipe.shape("FLF", "LGL", " D ");
            recipe.setIngredient('F', org.bukkit.Material.FIRE_CHARGE);
            recipe.setIngredient('L', org.bukkit.Material.LAVA_BUCKET);
            recipe.setIngredient('G', org.bukkit.Material.GOLD_BLOCK);
            recipe.setIngredient('D', org.bukkit.Material.NETHERITE_HELMET);
            if (!RelicTracker.isCrafted("ember_crown")) {
                getServer().addRecipe(recipe);
            }

        }

        // --- Eclipse Mantle ---
        {
            var key = new org.bukkit.NamespacedKey(this, "eclipse_mantle");
            var recipe = new org.bukkit.inventory.ShapedRecipe(key, EclipseMantle.createEclipseMantle(this));
            recipe.shape("OAO", "SCS", "ONO");
            recipe.setIngredient('O', org.bukkit.Material.OBSIDIAN);
            recipe.setIngredient('A', org.bukkit.Material.AMETHYST_SHARD);
            recipe.setIngredient('S', org.bukkit.Material.NETHER_STAR);
            recipe.setIngredient('C', org.bukkit.Material.NETHERITE_CHESTPLATE);
            recipe.setIngredient('N', org.bukkit.Material.ENDER_EYE);
            if (!RelicTracker.isCrafted("eclipse_mantle")) {
                getServer().addRecipe(recipe);
            }
        }

        // --- Soulbinder ---
        {
            var key = new org.bukkit.NamespacedKey(this, "soulbinder");
            var recipe = new org.bukkit.inventory.ShapedRecipe(key, Soulbinder.getSoulbinder());
            recipe.shape("SES", "EDE", "SES");
            recipe.setIngredient('S', org.bukkit.Material.SOUL_SAND);
            recipe.setIngredient('E', org.bukkit.Material.ENDER_PEARL);
            recipe.setIngredient('D', org.bukkit.Material.NETHERITE_SWORD);
            if (!RelicTracker.isCrafted("soulbinder")) {
                getServer().addRecipe(recipe);
            }
        }

        // --- Blood Reaver ---
        {
            var key = new org.bukkit.NamespacedKey(this, "blood_reaver");
            var recipe = new org.bukkit.inventory.ShapedRecipe(key, BloodReaver.getBloodReaver(this));
            recipe.shape("BNB", "NDN", "BEB");
            recipe.setIngredient('B', org.bukkit.Material.BLAZE_POWDER);
            recipe.setIngredient('N', org.bukkit.Material.NETHERITE_INGOT);
            recipe.setIngredient('D', org.bukkit.Material.NETHERITE_SWORD);
            recipe.setIngredient('E', org.bukkit.Material.TOTEM_OF_UNDYING);
            if (!RelicTracker.isCrafted("blood_reaver")) {
                getServer().addRecipe(recipe);
            }
        }

        // --- Avaris Prime ---
        {
            var key = new org.bukkit.NamespacedKey(this, "avaris_prime");
            var recipe = new org.bukkit.inventory.ShapedRecipe(key, AvarisPrime.getAvarisPrime(this));
            recipe.shape("GGG", "DPD", "EEE");
            recipe.setIngredient('G', org.bukkit.Material.GOLD_BLOCK);
            recipe.setIngredient('D', org.bukkit.Material.DIAMOND_BLOCK);
            recipe.setIngredient('P', org.bukkit.Material.NETHERITE_PICKAXE);
            recipe.setIngredient('E', org.bukkit.Material.EMERALD_BLOCK);

            if (!RelicTracker.isCrafted("avaris_prime")) {
                getServer().addRecipe(recipe);
            }
        }

        getLogger().info("🧱 Custom relic crafting recipes registered!");
    }

}
