package kaktsu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import javax.xml.stream.events.Namespace;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
public class EmberCrown implements Listener {

    private final Plugin plugin;

    public EmberCrown(Plugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public static ItemStack getEmberCrown(Plugin plugin) {
        return getCrown(plugin);
    }

    public static ItemStack getCrown(Plugin plugin) {
        ItemStack crown = ItemStack.of(Material.NETHERITE_HELMET);

        // +10 HP
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.itemAttributes();
        builder.addModifier(
                Attribute.MAX_HEALTH,
                new AttributeModifier(
                        new NamespacedKey(plugin, "max_health"),
                        10,
                        AttributeModifier.Operation.ADD_NUMBER
                )
        );
        crown.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());

        // Item name and model
        crown.setData(DataComponentTypes.ITEM_NAME, Component.text("Ember Crown", NamedTextColor.GOLD));
        crown.setData(DataComponentTypes.ITEM_MODEL, Key.key("kaktsu", "crown"));

        // Equippable
        crown.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.HEAD).build());

        // Max stack size
        crown.setData(DataComponentTypes.MAX_STACK_SIZE, 1);

        // Custom Model Data
        crown.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData());

        ItemMeta meta = crown.getItemMeta();
        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "relic_id"),
                PersistentDataType.STRING,
                "ember_crown"
        );
        crown.setItemMeta(meta);

        return crown;
    }


}


