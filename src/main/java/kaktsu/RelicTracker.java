package kaktsu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class RelicTracker {

    private static File file;
    private static FileConfiguration data;

    private static final Set<String> craftedRelics = new HashSet<>();

    // Call this from onEnable()
    public static void init(Plugin plugin) {
        file = new File(plugin.getDataFolder(), "relic_data.yml");

        if (!file.exists()) {
            try { file.createNewFile(); } catch (IOException ignored) {}
        }

        data = YamlConfiguration.loadConfiguration(file);

        craftedRelics.addAll(data.getStringList("crafted"));
    }

    public static boolean isCrafted(String relicId) {
        return craftedRelics.contains(relicId);
    }

    public static void markCrafted(String relicId, Player player) {
        craftedRelics.add(relicId);

        data.set("crafted", craftedRelics);
        save();

        Location loc = player.getLocation();
        Bukkit.broadcastMessage(
                "§6[Relic] §e" + player.getName() + " has forged §6" + relicId +
                        " §eat X:" + loc.getBlockX() + " Y:" + loc.getBlockY() + " Z:" + loc.getBlockZ()
        );
    }

    private static void save() {
        try { data.save(file); } catch (IOException ignored) {}
    }
}
