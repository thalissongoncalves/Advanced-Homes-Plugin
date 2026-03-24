package com.advancedhomes.managers;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.data.Home;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author thalissondev
 * Manager responsible for loading, storing, and managing player homes and player-specific settings.
 */
public class HomeManager {

    private final AdvancedHomesPlugin plugin;
    // Map<PlayerUUID, Map<HomeName, HomeData>>
    private final Map<UUID, Map<String, Home>> cachedHomes = new ConcurrentHashMap<>();
    // Map<PlayerUUID, CustomCooldown>
    private final Map<UUID, Integer> playerCooldowns = new ConcurrentHashMap<>();

    public HomeManager(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Set a new home for a player.
     */
    public void setHome(UUID uuid, String name, Location loc) {
        Map<String, Home> playerHomes = cachedHomes.computeIfAbsent(uuid, k -> new HashMap<>());
        Home home = Home.fromLocation(uuid, name, loc);
        playerHomes.put(name.toLowerCase(), home);
        savePlayerData(uuid);
    }

    /**
     * Delete a player's home by name.
     */
    public boolean deleteHome(UUID uuid, String name) {
        Map<String, Home> playerHomes = cachedHomes.get(uuid);
        if (playerHomes == null) return false;

        if (playerHomes.remove(name.toLowerCase()) != null) {
            savePlayerData(uuid);
            return true;
        }
        return false;
    }

    /**
     * Set a custom cooldown for a player.
     * @param cooldown In seconds. -1 to use default.
     */
    public void setPlayerCooldown(UUID uuid, int cooldown) {
        playerCooldowns.put(uuid, cooldown);
        savePlayerData(uuid);
    }

    /**
     * Get the effective cooldown for a player.
     */
    public int getPlayerCooldown(UUID uuid) {
        if (!playerCooldowns.containsKey(uuid)) {
            loadPlayerHomes(uuid);
        }
        int custom = playerCooldowns.getOrDefault(uuid, -1);
        if (custom == -1) {
            return plugin.getConfig().getInt("teleport.cooldown", 120);
        }
        return custom;
    }

    /**
     * Get a home for a player by name.
     */
    public Home getHome(UUID uuid, String name) {
        Map<String, Home> playerHomes = cachedHomes.get(uuid);
        if (playerHomes == null) {
            loadPlayerHomes(uuid);
            playerHomes = cachedHomes.get(uuid);
        }
        return (playerHomes != null) ? playerHomes.get(name.toLowerCase()) : null;
    }

    /**
     * Get all homes for a player.
     */
    public Map<String, Home> getHomes(UUID uuid) {
        Map<String, Home> playerHomes = cachedHomes.get(uuid);
        if (playerHomes == null) {
            loadPlayerHomes(uuid);
            playerHomes = cachedHomes.get(uuid);
        }
        return (playerHomes != null) ? Collections.unmodifiableMap(playerHomes) : Collections.emptyMap();
    }

    /**
     * Loads player data from playerdata/<uuid>.yml into cache.
     */
    public void loadPlayerHomes(UUID uuid) {
        File dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) dataFolder.mkdirs();

        File playerFile = new File(dataFolder, uuid.toString() + ".yml");
        if (!playerFile.exists()) {
            playerCooldowns.put(uuid, -1);
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        
        // Load Cooldown
        playerCooldowns.put(uuid, config.getInt("settings.cooldown", -1));

        // Load Homes
        ConfigurationSection homesSection = config.getConfigurationSection("homes");
        if (homesSection != null) {
            Map<String, Home> playerHomes = new HashMap<>();
            for (String homeName : homesSection.getKeys(false)) {
                ConfigurationSection detail = homesSection.getConfigurationSection(homeName);
                if (detail != null) {
                    Home home = new Home(
                            uuid,
                            homeName,
                            detail.getString("world"),
                            detail.getDouble("x"),
                            detail.getDouble("y"),
                            detail.getDouble("z"),
                            (float) detail.getDouble("yaw"),
                            (float) detail.getDouble("pitch")
                    );
                    playerHomes.put(homeName.toLowerCase(), home);
                }
            }
            cachedHomes.put(uuid, playerHomes);
        }
    }

    /**
     * Saves player's cached data to playerdata/<uuid>.yml.
     */
    public void savePlayerData(UUID uuid) {
        Map<String, Home> playerHomes = cachedHomes.get(uuid);
        int cooldown = playerCooldowns.getOrDefault(uuid, -1);

        File dataFolder = new File(plugin.getDataFolder(), "playerdata");
        File playerFile = new File(dataFolder, uuid.toString() + ".yml");

        YamlConfiguration config = new YamlConfiguration();
        
        // Save Settings
        config.set("settings.cooldown", cooldown);

        // Save Homes
        ConfigurationSection homesSection = config.createSection("homes");
        if (playerHomes != null) {
            for (Home home : playerHomes.values()) {
                ConfigurationSection detail = homesSection.createSection(home.name());
                detail.set("world", home.worldName());
                detail.set("x", home.x());
                detail.set("y", home.y());
                detail.set("z", home.z());
                detail.set("yaw", home.yaw());
                detail.set("pitch", home.pitch());
            }
        }

        try {
            config.save(playerFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data for " + uuid + ": " + e.getMessage());
        }
    }

    /**
     * Clear the cache.
     */
    public void clearCache() {
        cachedHomes.clear();
        playerCooldowns.clear();
    }
}
