package kaktsu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;

public class EmberCrownRecipe {
    public static ShapedRecipe create(Plugin plugin) {
        ItemStack crown = EmberCrown.getCrown(plugin);
        NamespacedKey key = new NamespacedKey(plugin, "ember_crown");
        ShapedRecipe recipe = new ShapedRecipe(key, crown);
        recipe.shape("NNN", "N N", " N ");
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        return recipe;
    }
}
